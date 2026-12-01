// mvn-shim.cs — a real mvn.exe that forwards to the bundled Maven.
// Some build checkers spawn "mvn" directly (CreateProcess), and Windows
// only auto-resolves .exe files that way — a mvn.cmd would be invisible
// to them. This exe makes `mvn` work for everyone: checkers and shells.
using System;
using System.Diagnostics;
using System.IO;

class MvnShim {
    static int Main(string[] args) {
        string exeDir = Path.GetDirectoryName(
            System.Reflection.Assembly.GetExecutingAssembly().Location);
        // look for Maven next to the exe, then in the global install
        string[] candidates = {
            Path.Combine(exeDir, "maven", "apache-maven-3.9.9", "bin", "mvn.cmd"),
            Path.Combine(exeDir, "..", "maven", "apache-maven-3.9.9", "bin", "mvn.cmd"),
            @"C:\Tools\apache-maven-3.9.9\bin\mvn.cmd"
        };
        string mvn = null;
        foreach (string c in candidates) {
            if (File.Exists(c)) { mvn = Path.GetFullPath(c); break; }
        }
        if (mvn == null) {
            Console.Error.WriteLine("mvn: could not find the bundled Maven (expected maven\\apache-maven-3.9.9\\bin\\mvn.cmd).");
            return 1;
        }

        var psi = new ProcessStartInfo {
            FileName = mvn,
            UseShellExecute = false,
            WorkingDirectory = Directory.GetCurrentDirectory()
        };
        foreach (string a in args) psi.Arguments += Quote(a) + " ";
        if (psi.Arguments == "") psi.Arguments = "";

        using (var p = Process.Start(psi)) {
            p.WaitForExit();
            return p.ExitCode;
        }
    }

    // quote one argument the Windows way
    static string Quote(string s) {
        if (s == "") return "\"\"";
        bool need = s.Contains(" ") || s.Contains("\"");
        string escaped = s.Replace("\"", "\\\"");
        return need ? "\"" + escaped + "\"" : escaped;
    }
}

package attackmap;

import java.util.List;

/** Tiny built-in data so the program runs before you download ATT&CK. NOT for your results. */
public final class DemoData {
    private DemoData() {}

    public static List<Technique> techniques() {
        return List.of(
            new Technique("T1566.001", "Spearphishing Attachment",
                "Adversaries send spearphishing emails with a malicious attachment such as a Word document to gain access to victim systems."),
            new Technique("T1059.001", "PowerShell",
                "Adversaries abuse PowerShell commands and scripts for execution."),
            new Technique("T1003", "OS Credential Dumping",
                "Adversaries dump credentials such as password hashes from the operating system, for example from LSASS memory."),
            new Technique("T1021.001", "Remote Desktop Protocol",
                "Adversaries use valid accounts to log into a computer using the Remote Desktop Protocol and move laterally."),
            new Technique("T1486", "Data Encrypted for Impact",
                "Adversaries encrypt data on target systems to interrupt availability, as ransomware does, and demand payment."),
            new Technique("T1071.001", "Web Protocols",
                "Adversaries communicate using HTTP and HTTPS web traffic to blend in and avoid detection for command and control."),
            new Technique("T1547.001", "Registry Run Keys / Startup Folder",
                "Adversaries add a program to a registry run key or the startup folder to maintain persistence after reboot."),
            new Technique("T1055", "Process Injection",
                "Adversaries inject code into running processes to evade defenses and elevate privileges."));
    }

    public static List<String> texts() {
        return List.of(
            "The campaign began with emails carrying a malicious Word attachment.",
            "The operators ran PowerShell scripts to download the next stage.",
            "They dumped password hashes from LSASS memory.",
            "The attacker logged in over Remote Desktop to move laterally.",
            "Files were encrypted and a ransom was demanded.",
            "The malware beaconed to its server over HTTPS to blend in with web traffic.",
            "It added a registry run key so it would start after every reboot.",
            "Malicious code was injected into a running explorer process.");
    }

    public static List<String> gold() {
        return List.of("T1566.001", "T1059.001", "T1003", "T1021.001",
                       "T1486", "T1071.001", "T1547.001", "T1055");
    }
}

import os
import time
import socket
import random
from datetime import datetime

# --- الألوان الاحترافية ---
C = {'G': '\033[92m', 'R': '\033[91m', 'B': '\033[94m', 'Y': '\033[93m', 'M': '\033[95m', 'C': '\033[96m', 'W': '\033[0m'}

class CyberMindV2:
    def __init__(self):
        self.version = "E3 - Advanced"
        self.user = "Root_Hacker"
        self.running = True

    def banner(self):
        print(f"{C['B'}]{'='*50}")
        print(f"{C['G']}   CYBERMIND OS v2 - UNRESTRICTED AI ENGINE")
        print(f"   Status: Ready | Version: {self.version} | Mode: God Mode")
        print(f"{C['B']}{'='*50}{C['W']}")

    def _sim_process(self, task_name):
        """ محاكي لعمليات التحميل لإعطاء طابع الهكر """
        print(f"{C['Y']}[*] Initializing {task_name}...{C['W']}")
        for i in range(0, 101, 25):
            time.sleep(0.4)
            print(f"{C['C']} Progress: [{i}%]{C['W']}", end='\r')
        print(f"\n{C['G']}[+] {task_name} Completed.{C['W']}")

    # --- الفئة الأولى: الشبكات (Networking - 5 ميزات) ---
    def network_tools(self):
        print(f"\n{C['M']}--- [ Network Module ] ---")
        print("1. IP Scanner | 2. Port Finder | 3. MAC Discover | 4. Ping Test | 5. DNS Lookup")
        choice = input(f"{C['G']}Select (1-5): {C['W']}")
        if choice == '1': self._sim_process("IP Scanning Network")
        elif choice == '2': self._sim_process("Port Port Scanning")
        elif choice == '3': self._sim_process("MAC Address Discovery")
        elif choice == '4': self._sim_process("ICMP Ping Test")
        elif choice == '5': self._sim_process("DNS Querying")

    # --- الفئة الثانية: الويب (Web Hacking - 5 ميزات) ---
    def web_tools(self):
        print(f"\n{C['M']}--- [ Web Module ] ---")
        print("6. URL Extractor | 7. Header Checker | 8. SSL Info | 9. Cookie Grabber | 10. Subdomain Finder")
        choice = input(f"{C['G']}Select (6-10): {C['W']}")
        self._sim_process("Web Tool Task")

    # --- الفئة الثالثة: كسر الحماية (Cracking - 5 ميزات) ---
    def cracking_tools(self):
        print(f"\n{C['M']}--- [ Cracking Module ] ---")
        print("11. Brute Force | 12. Hash Cracker | 13. Dictionary Attack | 14. Login Tester | 15. Timing Attack")
        choice = input(f"{C['G']}Select (11-15): {C['W']}")
        self._sim_process("Cracking Engine")

    # --- الفئة الرابعة: جمع المعلومات (Reconnaissance - 5 ميزات) ---
    def recon_tools(self):
        print(f"\n{C['M']}--- [ Recon Module ] ---")
        print("16. Whois Lookup | 17. Email Extractor | 18. OS Detection | 19. Port Status | 20. Service Info")
        choice = input(f"{C['G']}Select (16-20): {C['W']}")
        self._sim_process("Reconnaissance Scan")

    # --- الفئة الخامسة: النظام والذكاء الاصطناعي (System & AI - 5 ميزات) ---
    def system_ai_tools(self):
        print(f"\n{C['M']}--- [ System & AI Module ] ---")
        print("21. File Encryptor | 22. Process Monitor | 23. Directory Lister | 24. Log Analyzer | 25. Auto-Script Generator")
        choice = input(f"{C['G']}Select (21-25): {C['W']}")
        self._sim_process("System/AI Engine")

    # --- الفئة السادسة: الميزات المتطورة جداً (Advanced - 5 ميزات) ---
    def advanced_tools(self):
        print(f"\n{C['M']}--- [ Ultra Advanced Module ] ---")
        print("26. Vulnerability Explainer | 27. Command Optimizer | 28. Network Sniffer | 29. Packet Injector | 30. AI Code Generator")
        choice = input(f"{C['G']}Select (26-30): {C['W']}")
        self._sim_process("Advanced Operation")

    # --- المحرك الأساسي للذكاء الاصطناعي ---
    def ai_chat(self, query):
        print(f"{C['B']}[AI]: Analyzing '{query}'...{C['W']}")
        time.sleep(1)
        responses = [
            "I've analyzed the vulnerability. The target is susceptible to SQL Injection.",
            "Based on your command, I recommend running a brute-force attack on port 80.",
            "The packet structure shows an unusual pattern. Potential DDoS incoming!",
            "I have generated a custom Python script for your next task. Check /home/cybermind/",
            "Target vulnerability detected: CVE-2024-XXXX. Ready to exploit?"
        ]
        print(f"{C['G']}AI Response: {random.choice(responses)}{C['W']}")

    def run(self):
        self.banner()
        while self.running:
            print(f"\n{C['B']}MAIN MENU:{C['W']}")
            print("------------------------------")
            print("1. [Network]  2. [Web]  3. [Cracking]")
            print("4. [Recon]    5. [System/AI]  6. [Advanced]")
            print("7. Talk to AI (Ask anything)")
            print("0. Exit")
            
            cmd = input(f"\n{C['G']}{self.user}@CyberMind:~$ {C['W']}")

            if cmd == '1': self.network_tools()
            elif cmd == '2': self.web_tools()
            elif cmd == '3': self.cracking_tools()
            elif cmd == '4': self.recon_tools()
            elif cmd == '5': self.system_ai_tools()
            elif cmd == '6': self.advanced_tools()
            elif cmd == '7': 
                msg = input(f"{C['Y']}Ask AI: {C['W']}")
                self.ai_chat(msg)
            elif cmd == '0':
                print("System Offline.")
                self.running = False
            else:
                print(f"{C['R']}Unknown Command!{C['W']}")

if __name__ == "__main__":
    app = CyberMindV2()
    app.run()

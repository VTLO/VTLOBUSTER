<p align="center"><img src="docs/banner.svg" alt="VTLOBUSTER" width="100%"></p>

# Gobuster (Android)

A native Android app for directory/file brute-forcing, inspired by the
[gobuster](https://github.com/OJ/gobuster) `dir` mode. Enter a target URL and a
wordlist, and the app requests each candidate path concurrently (with optional
file extensions) and lists the responses whose status codes count as a hit.

> ⚠️ Only scan systems you are explicitly authorized to test.

## Build

Requirements: Android SDK (platform `android-36.1`, build-tools `36.1.0`) and JDK 17+.
The Gradle wrapper pins the required Gradle version.

```bash
# Decode the bundled debug keystore (needed for the debug signing config)
base64 -d debug.keystore.base64 > debug.keystore

# Point Gradle at your SDK (or export ANDROID_HOME)
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# Run unit tests and build the debug APK
./gradlew testDebugUnitTest assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Usage

1. Launch the app and enter a **Target URL** (e.g. `https://example.com`).
2. Optionally set file **Extensions** (`php,html,js`), **Threads**, and status
   codes to exclude (default `404`).
3. Paste or edit the **Wordlist** (one entry per line; `#` lines are ignored).
4. Tap **Start scan**. Hits appear live with their status code, size, and any
   redirect target. **Stop** cancels an in-progress scan.

---

The original gobuster CLI documentation is retained below for reference.

## 💻 Introduction
A fast and flexible brute-forcing tool written in Go

Gobuster is a high-performance directory/file, DNS and virtual host brute-forcing tool written in Go. It's designed to be fast, reliable, and easy to use for security professionals and penetration testers.

✨ Features
🚀 High Performance: Multi-threaded scanning with configurable concurrency
🔍 Multiple Modes: Directory, DNS, virtual host, S3, GCS, TFTP, and fuzzing modes
🛡️ Security Focused: Built for penetration testing and security assessments
🐳 Docker Support: Available as a Docker container
🔧 Extensible: Pattern-based scanning and custom wordlists
🎯 What Can Gobuster Do?
Web Directory/File Enumeration: Discover hidden directories and files on web servers
DNS Subdomain Discovery: Find subdomains with wildcard support
Virtual Host Detection: Identify virtual hosts on target web servers
Cloud Storage Enumeration: Discover open Amazon S3 and Google Cloud Storage buckets
TFTP File Discovery: Find files on TFTP servers
Custom Fuzzing: Flexible fuzzing with customizable parameters
🚀 Quick Start
```bash

Install gobuster
go install github.com/OJ/gobuster/v3@latest

Basic directory enumeration
gobuster dir -u https://example.com -w /path/to/wordlist.txt

DNS subdomain enumeration
gobuster dns -do example.com -w /path/to/wordlist.txt

Virtual host discovery
gobuster vhost -u https://example.com -w /path/to/wordlist.txt

S3 bucket enumeration
gobuster s3 -w /path/to/bucket-names.txt ```

📦 Installation
Quick Install (Recommended)
```bash go install github.com/OJ/gobuster/v3@latest ```

Requirements: Go 1.24 or higher

Alternative Installation Methods
Using Binary Releases
Download pre-compiled binaries from the releases page.

Using Docker
```bash

Pull the latest image
docker pull ghcr.io/oj/gobuster:latest

Run gobuster in Docker
docker run --rm -it ghcr.io/oj/gobuster:latest dir -u https://example.com -w /usr/share/wordlists/dirb/common.txt ```

Building from Source
```bash git clone https://github.com/OJ/gobuster.git cd gobuster go mod tidy go build ```

Troubleshooting Installation
If you encounter issues:

Ensure Go version 1.24+ is installed: go version
Check your $GOPATH and $GOBIN environment variables
Verify $GOPATH/bin is in your $PATH
🎯 Usage
Gobuster uses a mode-based approach. Each mode is designed for specific enumeration tasks:

```bash gobuster [mode] [options] ```

Getting Help
```bash gobuster help # Show general help gobuster help [mode] # Show help for specific mode gobuster [mode] --help # Alternative help syntax ```

📊 Available Modes
🌐 Directory Mode (`dir`)
Enumerate directories and files on web servers.

Basic Usage:

```bash gobuster dir -u https://example.com -w wordlist.txt ```

Advanced Options:

```bash

With file extensions
gobuster dir -u https://example.com -w wordlist.txt -x php,html,js,txt

With custom headers and cookies
gobuster dir -u https://example.com -w wordlist.txt -H "Authorization: Bearer token" -c "session=value"

Show response length
gobuster dir -u https://example.com -w wordlist.txt -l

Filter by status codes
gobuster dir -u https://example.com -w wordlist.txt -s 200,301,302 ```

🔍 DNS Mode (`dns`)
Discover subdomains through DNS resolution.

Basic Usage:

```bash gobuster dns -do example.com -w wordlist.txt ```

Advanced Options:

```bash

Use custom DNS server
gobuster dns -do example.com -w wordlist.txt -r 8.8.8.8:53

Increase threads for faster scanning
gobuster dns -do example.com -w wordlist.txt -t 50 ```

🏠 Virtual Host Mode (`vhost`)
Discover virtual hosts on web servers.

Basic Usage:

```bash gobuster vhost -u https://example.com --append-domain -w wordlist.txt ```

☁️ S3 Mode (`s3`)
Enumerate Amazon S3 buckets.

Basic Usage:

```bash gobuster s3 -w bucket-names.txt ```

With Debug Output:

```bash gobuster s3 -w bucket-names.txt --debug ```

🖥️ TFTP Mode (`tftp`)
Enumerate files on tftp servers.

Basic Usage:

```bash gobuster tftp -s 10.0.0.1 -w wordlist.txt ```

☁️ GCS Mode (`gcs`)
Enumerate Google Cloud Storage Buckets.

Basic Usage:

```bash gobuster gcs -w bucket-names.txt ```

With Debug Output:

```bash gobuster gcs -w bucket-names.txt --debug ```

🔧 Fuzz Mode (`fuzz`)
Custom fuzzing with the FUZZ keyword.

Basic Usage:

```bash gobuster fuzz -u https://example.com?FUZZ=test -w wordlist.txt ```

Advanced Examples:

```bash

Fuzz URL parameters
gobuster fuzz -u https://example.com?param=FUZZ -w wordlist.txt

Fuzz headers
gobuster fuzz -u https://example.com -H "X-Custom-Header: FUZZ" -w wordlist.txt

Fuzz POST data
gobuster fuzz -u https://example.com -d "username=admin&password=FUZZ" -w passwords.txt ```

💰 Support
Backers on Open Collective</a>](https://opencollective.com/gobuster) <a href=![Sponsors on Open Collective" />

Love this tool? Back it!
If you're backing us already, you rock. If you're not, that's cool too! Want to back us? Become a backer!

Backers</a>

All funds that are donated to this project will be donated to charity. A full log of charity donations will be available in this repository as they are processed.

💡 Common Use Cases
Web Application Security Testing
```bash

Comprehensive directory enumeration
gobuster dir -u https://target.com -w /usr/share/wordlists/dirbuster/directory-list-2.3-medium.txt -x php,html,js,txt,asp,aspx,jsp

API endpoint discovery
gobuster dir -u https://api.target.com -w /usr/share/wordlists/dirb/common.txt -x json

Admin panel discovery
gobuster dir -u https://target.com -w admin-panels.txt -s 200,301,302,403 ```

DNS Reconnaissance
```bash

Comprehensive subdomain enumeration
gobuster dns -do target.com -w /usr/share/wordlists/dnsrecon/subdomains-top1mil-5000.txt -t 50 ```

Cloud Storage Assessment
```bash

S3 bucket enumeration with patterns
gobuster s3 -w company-names.txt -v

GCS bucket enumeration
gobuster gcs -w company-names.txt -v ```

🔧 Troubleshooting
Common Issues
"Permission Denied" or "Access Denied"
Try reducing thread count with -t flag
Add delays between requests with --delay
Use different user agent with -a flag
"Connection Timeout"
Increase timeout with --timeout flag
Reduce thread count for slower targets
Check your internet connection
"No Results Found"
Verify the target URL is accessible
Try different wordlists
Check status code filtering with -s flag
Performance Issues
Slow Scanning
Increase thread count with -t flag (but be careful not to overwhelm the target)
Use smaller, more targeted wordlists
🎯 Best Practices
Security Testing Guidelines
Always get proper authorization before testing any target
Start with low thread counts to avoid overwhelming servers
Use appropriate wordlists for the target technology
Respect rate limits and implement delays if needed
Monitor your network traffic to avoid detection
Wordlist Selection
For web applications: Use technology-specific wordlists (PHP, ASP.NET, etc.)
For APIs: Focus on common API endpoints and versioning patterns
For DNS: Use subdomain-specific wordlists with common patterns
For cloud storage: Use company/brand-specific patterns
Output Management
```bash

Save results to file
gobuster dir -u https://example.com -w wordlist.txt -o results.txt

Use quiet mode for clean output
gobuster dir -u https://example.com -w wordlist.txt -q ```

📚 Additional Resources
Recommended Wordlists
SecLists: https://github.com/danielmiessler/SecLists
FuzzDB: https://github.com/fuzzdb-project/fuzzdb
Seclists DNS: https://github.com/danielmiessler/SecLists/tree/master/Discovery/DNS
Happy hacking! 🚀

Remember: Always test responsibly and with proper authorization.

Changes
3.8.2
3.8.1
3.8
3.7
3.6
3.5
3.4
3.3
3.2
3.1
3.0

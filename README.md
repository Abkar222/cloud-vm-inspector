# Cloud VM Inspector

This Java CLI reports runtime properties on a local Linux VM and an AWS EC2 instance. It uses only the JDK. The caller supplies the environment label. The program does not identify a cloud provider or assess system health.

## Files and requirements

- `Main.java` contains the application.
- `.gitignore` excludes compiled classes and common local credential files.
- Use Git, a JDK (17 or later) and HTTPS access to GitHub. Run the commands in a fresh working directory.

## Local VM

Boot Alpine Linux in VirtualBox with NAT networking. In a diskless Alpine session, log in as root on the VM console and obtain a DHCP lease if needed. Enable the main and community repositories for the installed release.

```sh
udhcpc -i eth0
setup-apkrepos -c -f
apk add git openjdk17-jdk
git clone https://github.com/ABKAR2/cloud-vm-inspector.git
cd cloud-vm-inspector
git rev-parse HEAD
java -version
javac Main.java
java Main LOCAL_VM
```

## AWS EC2

Use an authorized Linux instance. Restrict SSH to your own source address and verify the server fingerprint before connecting. On Amazon Linux 2023, use the following commands inside the session.

```sh
sudo dnf install -y git java-17-amazon-corretto-devel
git clone https://github.com/ABKAR2/cloud-vm-inspector.git
cd cloud-vm-inspector
git rev-parse HEAD
java -version
javac Main.java
java Main AWS_EC2
```

## Verification

Compare the full commit IDs and check for `Application execution: SUCCESS` and exit code 0 on each VM. The reported heap limit belongs to the JVM. The disk figure is usable space on the filesystem containing the working directory. Hostname and filesystem information may be unavailable.

On Windows 10 with JDK 27.0.1.0.3, `javac --release 17 Main.java` compiled successfully. The `WINDOWS_DEV` run returned 0 and the missing-label test returned 2.

## Cleanup

Keep the evidence before shutting down the diskless VM. Review the EC2 instance and its storage in the AWS console. Stop or terminate the instance when authorized. Stopped instances can still incur storage charges.

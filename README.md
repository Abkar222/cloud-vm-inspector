# Cloud VM Inspector

This Java CLI reports runtime properties on a local Linux VM and an AWS EC2 instance. It uses only the JDK. The caller supplies the environment label. The program does not identify a cloud provider or assess system health.

## Files and requirements

- `Main.java` contains the application.
- `.gitignore` excludes compiled classes and common local credential files.
- Use Git, a JDK (17 or later) and HTTPS access to GitHub. Run the commands in a fresh working directory.

## Local VM

Create a VirtualBox VM with one CPU, 512 MiB RAM, NAT networking and no disk. Boot it from the [Alpine Virtual 3.22.8 x86_64 ISO](https://dl-cdn.alpinelinux.org/alpine/v3.22/releases/x86_64/alpine-virt-3.22.8-x86_64.iso) after checking the published SHA-256 digest. Log in as root on a fresh diskless VM console. Adjust the interface name if necessary.

```sh
hostname ceng459-local
echo 127.0.1.1 ceng459-local >> /etc/hosts
ip link set eth0 up
udhcpc -i eth0 -n
for repo in main community; do
    echo https://dl-cdn.alpinelinux.org/alpine/v3.22/$repo >> /etc/apk/repositories
done
mount -o remount,size=320M /
apk add --no-cache git openjdk17-jdk
git clone https://github.com/Abkar222/cloud-vm-inspector.git
cd cloud-vm-inspector
git checkout --detach 58fa3cd68be9c25deaeeffa9d37abc50d62ef07a
git rev-parse HEAD
sha256sum Main.java
java -version
javac Main.java
java Main LOCAL_VM
echo "exit=$?"
```

If the JDK installation reports `No space left on device`, check that the `mount` command ran first, then repair the package with `apk fix --no-cache openjdk17-jmods`.

## AWS EC2

Use an authorized Linux instance. Restrict SSH to your own source address and verify the server fingerprint before connecting. On Amazon Linux 2023, use the following commands inside the session.

```sh
sudo dnf install -y git java-17-amazon-corretto-devel
git clone https://github.com/Abkar222/cloud-vm-inspector.git
cd cloud-vm-inspector
git checkout --detach 58fa3cd68be9c25deaeeffa9d37abc50d62ef07a
git rev-parse HEAD
sha256sum Main.java
java -version
javac Main.java
java Main AWS_EC2
echo "exit=$?"
```

## Verification

Compare the full commit IDs and check for `Application execution: SUCCESS` and exit code 0 on each VM. The reported heap limit belongs to the JVM. The disk figure is usable space on the filesystem containing the working directory. Hostname and filesystem information may be unavailable.

On Windows 10 with JDK 27.0.1.0.3, `javac -J-Xmx64m --release 17 Main.java` compiled successfully. The `java -Xmx32m Main WINDOWS_DEV` run returned 0 and the missing-label test returned 2.

On 30 December 2026 both guests cloned commit `58fa3cd68be9c25deaeeffa9d37abc50d62ef07a`, compiled it and returned exit code 0. The SHA-256 digest of `Main.java` was `b8c0f2e6b434858065a6095fba5ea6291591dddb0431084021597d16d5182860` on each guest. Later commits change only this README.

| Reading | VirtualBox | AWS EC2 |
|---|---|---|
| Guest | Alpine Linux 3.22 | Amazon Linux 2023, t3.micro |
| Java runtime | 17.0.19+10-alpine-r0 | 17.0.21.1+2-LTS |
| Available processors | 1 | 2 |
| Maximum JVM heap | 121.8 MiB | 222.4 MiB |
| Usable working directory space | 0.03 GiB | 6.05 GiB |
| Result | SUCCESS, exit 0 | SUCCESS, exit 0 |

## Cleanup

Keep the evidence before shutting down the diskless VM. Review the EC2 instance and its storage in the AWS console. Stop or terminate the instance when authorized. Stopped instances can still incur storage charges.

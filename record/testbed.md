# Testbed inventory

Every device used for validation or experiments, the network that connects them, and which
of them form the benchmark testbed. A run record refers to devices by the **Name** column,
so names never change; a device that leaves the testbed keeps its row, marked retired.

Fill a row from the device itself with the commands under [Collecting a row](#collecting-a-row),
not from memory. Unknown values are written `?`, never guessed.

## Devices

| Name | Role | Model (year) | CPU model, architecture | Cores | RAM | Storage | OS, kernel or Android (API) | Java | Network attachment |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `control-1` | Core, broker | ? | ? | ? | ? | ? | ? | 21 (?) | ? |
| `linux-1` | Linux agent | ? | ? | ? | ? | ? | ? | ? | ? |
| `tablet-a5` | Android agent | Samsung SM-T285M (?) | ?, armeabi-v7a | 4 | 1416 MB | ? | Android 5.1.1 (API 22) | — | Wi-Fi, 2.4 GHz |
| `phone-a16` | Android agent | Samsung Galaxy S23+, SM-S916B (?) | ?, arm64-v8a | 8 | 7072 MB | ? | Android 17 (API 37) since December 2026, before that Android 16 (API 36) | — | Wi-Fi (?) |

Roles: **Core, broker** runs Phoenix Core and Mosquitto (and, in comparisons, the other
systems' control planes); **Linux agent** and **Android agent** run a Phoenix agent (and, for
Linux, the other systems' workers).

## Network

| Item | Value |
| --- | --- |
| Router or switch | ? (model) |
| Wi-Fi band and standard | ? (for example 5 GHz, 802.11ac) |
| Wired machines | ? |
| Addressing | ? (DHCP reservations or static; the broker certificate names the control machine's address) |
| Clock synchronisation | ? (chrony on Linux machines, server used) |
| Other traffic on the network during runs | ? |

## Benchmark testbed

Comparisons with k3s, k0s and Oakestra need **one control machine** and **at least two
Linux workers of a similar class**: with one worker, placement, recovery after a worker
failure and spreading load cannot be measured at all, and workers of very different classes
make every difference between systems hard to attribute.

What the workers need for the comparison systems: a 64-bit CPU (x86_64 or arm64), enough RAM
for a container runtime plus the workload (plan on 2 GB or more; each system's exact minimum
goes in its install notes under `deploy/`), a kernel with cgroups usable by containers
(`cgroup2fs` below, or v1 with the memory controller enabled), and preferably a wired
connection, so Wi-Fi does not dominate latency results.

| Role | Device | Why this one |
| --- | --- | --- |
| Control machine | ? | |
| Worker 1 | ? | |
| Worker 2 | ? | |

**Shortfall.** If fewer than two suitable workers are available, write here what will be
borrowed (whose machine, from when) or emulated (several agent processes on one machine).
Emulated runs are labelled as such in their record and in every figure that uses them.

- ?

Devices outside the benchmark testbed (the Android devices, older laptops) are still used for
validation and for the reach comparison: which devices each system can use at all.

## Collecting a row

Linux:

```bash
cat /sys/devices/virtual/dmi/id/sys_vendor /sys/devices/virtual/dmi/id/product_name  # model
lscpu | grep -E 'Model name|Architecture|^CPU\(s\)'                                  # CPU, cores
free -h | awk '/Mem:/ {print $2}'                                                    # RAM
lsblk -d -o NAME,SIZE,ROTA,TYPE | grep disk                                          # storage (ROTA 1 = HDD)
. /etc/os-release && echo "$PRETTY_NAME"; uname -r                                   # OS, kernel
java -version 2>&1 | head -1                                                         # Java
stat -fc %T /sys/fs/cgroup                                                           # cgroup2fs = cgroup v2
ip -br link; iw dev 2>/dev/null | grep -E 'channel|ssid'                             # network
```

Android (with USB debugging on):

```bash
adb shell getprop ro.product.manufacturer; adb shell getprop ro.product.model
adb shell getprop ro.build.version.release; adb shell getprop ro.build.version.sdk
adb shell getprop ro.product.cpu.abi; adb shell cat /proc/cpuinfo | grep -E 'Hardware|processor' | sort | uniq -c
adb shell cat /proc/meminfo | head -1
adb shell df /data
```

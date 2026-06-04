"""Validate ELM327 emulator: full handshake + PID polling, prompt-paced."""
import socket
import subprocess
import time
import sys

# Start emulator with echo off by default
proc = subprocess.Popen(
    [sys.executable, "-m", "elm", "-n", "35000", "-e"],
    stdin=subprocess.PIPE,
    stdout=subprocess.PIPE,
    stderr=subprocess.PIPE
)

time.sleep(2)

if proc.poll() is not None:
    out, _ = proc.communicate()
    print(f"Emulator exited early: {out.decode()[:500]}")
    sys.exit(1)

def send_recv(sock, cmd, timeout=3):
    """Send a command, read until '>' prompt, return response lines."""
    sock.send(f"{cmd}\r".encode())
    sock.settimeout(timeout)
    data = b""
    while True:
        try:
            chunk = sock.recv(4096)
            if not chunk:
                break
            data += chunk
            if b">" in data:
                break
        except socket.timeout:
            break
    return data.decode("ascii", errors="replace")

try:
    s = socket.socket()
    s.settimeout(5)
    s.connect(("localhost", 35000))

    tests = []

    # 1. Reset
    resp = send_recv(s, "ATZ")
    ok = "ELM327" in resp
    tests.append(("ATZ", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  ATZ    -> {resp.strip()!r}")

    # 2. Echo off
    resp = send_recv(s, "ATE0")
    ok = "OK" in resp
    tests.append(("ATE0", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  ATE0   -> {resp.strip()!r}")

    # 3. Linefeed off
    resp = send_recv(s, "ATL0")
    ok = "OK" in resp
    tests.append(("ATL0", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  ATL0   -> {resp.strip()!r}")

    # 4. Headers off
    resp = send_recv(s, "ATH0")
    ok = "OK" in resp
    tests.append(("ATH0", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  ATH0   -> {resp.strip()!r}")

    # 5. Auto protocol
    resp = send_recv(s, "ATSP0")
    ok = "OK" in resp
    tests.append(("ATSP0", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  ATSP0  -> {resp.strip()!r}")

    # 6. Supported PIDs 01-20
    resp = send_recv(s, "0100", timeout=8)
    # SEARCHING... is normal on first Mode 01; the data follows
    ok = "41 00" in resp
    tests.append(("0100", ok, resp[:100]))
    print(f"  {'PASS' if ok else 'FAIL'}  0100   -> {resp.strip()[:100]!r}")

    # 7. RPM
    resp = send_recv(s, "010C")
    ok = "41 0C" in resp and "NO DATA" not in resp
    tests.append(("010C (RPM)", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  010C   -> {resp.strip()!r}")

    # 8. Coolant temp
    resp = send_recv(s, "0105")
    ok = "41 05" in resp and "NO DATA" not in resp
    tests.append(("0105 (Coolant)", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  0105   -> {resp.strip()!r}")

    # 9. Vehicle speed
    resp = send_recv(s, "010D")
    ok = "41 0D" in resp and "NO DATA" not in resp
    tests.append(("010D (Speed)", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  010D   -> {resp.strip()!r}")

    # 10. Throttle position
    resp = send_recv(s, "0111")
    ok = "41 11" in resp and "NO DATA" not in resp
    tests.append(("0111 (Throttle)", ok, resp))
    print(f"  {'PASS' if ok else 'FAIL'}  0111   -> {resp.strip()!r}")

    s.close()

    passed = sum(1 for _, ok, _ in tests if ok)
    total = len(tests)
    print(f"\n  {passed}/{total} tests passed")

    if passed == total:
        print("  ELM327 emulator validated successfully.")
    else:
        failed = [(name, resp) for name, ok, resp in tests if not ok]
        for name, resp in failed:
            print(f"  FAILED: {name}")
        sys.exit(1)

finally:
    proc.terminate()
    proc.wait()

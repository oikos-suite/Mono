"""Installs Mono, walks through it and takes a picture of each screen; fails on the first crash."""
import glob, os, re, subprocess, sys, time
import xml.etree.ElementTree as ET

os.makedirs("shots", exist_ok=True)
step = 0
problems = []


def sh(*a, check=False, **k):
    r = subprocess.run(["adb", *a], capture_output=True, text=True, timeout=120, **k)
    if check and r.returncode:
        raise SystemExit(f"adb {a}: {r.stdout}{r.stderr}")
    return (r.stdout + r.stderr).strip()


def shell(c):
    return sh("shell", c)


def crashed(where):
    log = sh("logcat", "-b", "crash", "-d", "-v", "brief")
    if "com.wander.mono" in log:
        print(f"!! CRASH at {where}\n{log[:9000]}", flush=True)
        problems.append(f"crash at {where}")
        shell("logcat -b crash -c")


def shot(name, wait=1.2):
    global step
    time.sleep(wait)
    step += 1
    with open(f"shots/{step:02d}-{name}.png", "wb") as f:
        f.write(subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout)
    crashed(name)
    print("shot", step, name, flush=True)


def nodes():
    for _ in range(3):
        shell("uiautomator dump /sdcard/u.xml")
        x = shell("cat /sdcard/u.xml")
        try:
            return list(ET.fromstring(x[x.index("<?xml"):x.rindex(">") + 1]).iter("node"))
        except (ValueError, ET.ParseError):
            time.sleep(1)
    return []


def find(text, exact=False):
    for n in nodes():
        for t in (n.get("text") or "", n.get("content-desc") or ""):
            if t == text or (not exact and t.lower().startswith(text.lower())):
                a, b, c, d = map(int, re.findall(r"\d+", n.get("bounds")))
                return (a + c) // 2, (b + d) // 2
    return None


def tap(text, wait=1.0, exact=False, long=False):
    at = find(text, exact)
    if not at:
        seen = sorted({t for n in nodes() for t in (n.get("text"), n.get("content-desc")) if t})
        print(f"?? no '{text}' among {seen[:40]}", flush=True)
        problems.append(f"no '{text}'")
        return False
    x, y = at
    shell(f"input swipe {x} {y} {x} {y} 900" if long else f"input tap {x} {y}")
    time.sleep(wait)
    return True


def key(k, wait=1.0):
    shell(f"input keyevent {k}")
    time.sleep(wait)


def size():
    return map(int, re.findall(r"(\d+)x(\d+)", shell("wm size"))[-1])


def swipe(x1, y1, x2, y2, ms=250, wait=1.2):
    w, h = size()
    shell(f"input swipe {int(w*x1)} {int(h*y1)} {int(w*x2)} {int(h*y2)} {ms}")
    time.sleep(wait)


def guard(name, f):
    try:
        f()
    except Exception as e:
        print(f"?? {name}: {type(e).__name__} {e}", flush=True)
        problems.append(name)
    crashed(name)


def home(pkg):
    shell(f"am start -W -a android.intent.action.MAIN -c android.intent.category.HOME -n {pkg}/com.wander.mono.MainActivity")
    time.sleep(1.5)


def notes():
    shell("cmd notification post -S messaging --conversation Lea --message 'Lea:See you at 7?' -t Lea m1 'See you at 7?'")
    shell("cmd notification post -S bigtext -t Note n2 'Milk, bread and a very long line to see how it ends when it does not fit'")


def setup(pkg):
    home(pkg)
    shot("setup-welcome", 2.5)
    tap("Get started")
    shot("setup-apps")
    for app in ("Phone", "Messag", "Camera", "Chrome", "Contacts", "Calendar"):
        at = find(app)
        if at:
            shell(f"input tap {at[0]} {at[1]}")
            time.sleep(.6)
    shot("setup-picked")
    tap("Another app")
    shot("setup-another-app", 2)
    tap("Settings")
    shot("setup-back-from-drawer", 2)
    tap("Continue")
    shot("setup-access")
    if find("Is the switch"):
        tap("Is the switch")
        shot("setup-help-sheet")
        key(4)
    shell(f"cmd notification allow_listener {pkg}/com.wander.mono.core.notifications.MonoNotificationListener")
    shell("am start -a android.settings.SETTINGS")
    time.sleep(2)
    home(pkg)
    shot("setup-calendar", 2)
    shell(f"pm grant {pkg} android.permission.READ_CALENDAR")
    tap("Show my events")
    shot("home", 2.5)


def walk(pkg):
    notes()
    home(pkg)
    shot("home-notes", 2)
    swipe(.5, .3, .5, .3, 900)
    shot("sheet-home")
    if tap("Settings", 0):
        time.sleep(.12)
        shot("settings-growing", 0)
        shot("settings-hub")
        for page in ("Home", "Appearance", "Drawer", "Focus", "Privacy"):
            if tap(page, 0):
                shot("page-" + page + "-growing", .05)
                shot("page-" + page, 1.5)
                swipe(.5, .8, .5, .2)
                swipe(.5, .8, .5, .1)
                shot("page-" + page + "-end")
                key(4)
        key(4)
    home(pkg)
    swipe(.5, .75, .5, .25)
    shot("drawer")
    swipe(.5, .75, .5, .15)
    shot("drawer-down")
    home(pkg)
    tap("Search", 1.5)
    shell("input text ca")
    shot("search")
    key(4), key(4), key(4)
    home(pkg)
    for row in ("Settings", "Phone", "Camera"):
        if find(row):
            tap(row, long=True)
            shot("sheet-app", 1.5)
            break
    key(4)
    tap("Phone", 0) if find("Phone") else None
    time.sleep(2)
    home(pkg)
    swipe(.98, .5, .98, .7, 700)
    shot("home-rail")
    home(pkg)
    swipe(.5, .2, .5, .6)
    shot("pulled-down")
    key(4)
    home(pkg)


def clean(pkg):
    shell(f"cmd role add-role-holder android.app.role.HOME {pkg}")
    shell(f"cmd package set-home-activity {pkg}/com.wander.mono.MainActivity")


subprocess.run("""set -e
BT=$(ls -d $ANDROID_HOME/build-tools/* | sort -V | tail -1)
keytool -genkeypair -keystore k.jks -storepass android -keypass android -alias a -keyalg RSA -dname CN=t -validity 100
for f in apks/*.apk; do $BT/zipalign -f -p 4 $f a.apk; $BT/apksigner sign --ks k.jks --ks-pass pass:android --out $f a.apk; done
""", shell=True, check=True)
shell("settings put global development_settings_enabled 1")
shell("settings put secure navigation_mode 2")
shell("cmd overlay enable com.android.internal.systemui.navbar.gestural")

print("== the build that ships, from nothing", flush=True)
print(sh("install", "-g", "apks/new-release.apk"), flush=True)
shell("appops set com.wander.mono POST_NOTIFICATION allow")
shell("logcat -b crash -c")
clean("com.wander.mono")
guard("setup", lambda: setup("com.wander.mono"))
guard("walk", lambda: walk("com.wander.mono"))


def turned():
    shell("settings put system accelerometer_rotation 0; settings put system user_rotation 1")
    home("com.wander.mono")
    shot("landscape", 3)
    shell("settings put system user_rotation 0")
    shell("wm size 1600x2560; wm density 240; settings put system user_rotation 1")
    time.sleep(4)
    home("com.wander.mono")
    shot("wide", 3)
    if find("Search"):
        tap("Search", 2)
        shell("input text ca")
        shot("wide-search")
        key(4), key(4), key(4)
    shell("settings put system user_rotation 0; wm size reset; wm density reset")
    time.sleep(3)


guard("turned", turned)
shell("cmd uimode night yes")
home("com.wander.mono")
shot("dark", 3)
shell("settings put system font_scale 2.0")
home("com.wander.mono")
shot("font-200", 3)
shell("settings put system font_scale 1.0; cmd uimode night no")

print("== 0.8.2, then this one over it", flush=True)
D = "com.wander.mono.debug"
sh("uninstall", "com.wander.mono")
print(sh("install", "-g", "apks/old-debug.apk"), flush=True)
clean(D)


def old():
    home(D)
    for _ in range(9):
        for word in ("Continue", "Skip", "Start", "Add to home"):
            if word == "Add to home" and find(word):
                for app in ("Phone", "Camera", "Contacts", "Calendar"):
                    at = find(app)
                    shell(f"input tap {at[0]} {at[1]}") if at else None
            at = find(word, exact=True)
            if at:
                shell(f"input tap {at[0]} {at[1]}")
                time.sleep(1.2)
                break
    shell(f"cmd notification allow_listener {D}/com.wander.mono.core.notifications.MonoNotificationListener")
    shot("old-home", 2)


guard("old", old)
print(sh("install", "-r", "-g", "apks/new-debug.apk"), flush=True)
guard("upgraded", lambda: (home(D), shot("upgraded", 3), walk(D)))

print("== errors Mono logged", flush=True)
print("\n".join(l for l in sh("logcat", "-d", "-v", "brief", "*:E").splitlines() if "wander" in l.lower())[:4000])
print("PROBLEMS:", problems, flush=True)
sys.exit(1 if any(p.startswith("crash") for p in problems) else 0)

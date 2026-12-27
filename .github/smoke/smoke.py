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
    """A text message through the phone's own app, and a timer in its clock: what a real phone would say."""
    sh("emu", "sms", "send", "5551234", "See you at 7? I booked the table by the window")
    shell("am start -a android.intent.action.SET_TIMER --ei android.intent.extra.alarm.LENGTH 900 "
          "--ez android.intent.extra.alarm.SKIP_UI true")
    time.sleep(3)


def helper(what):
    shell(f"am start -n t.helper/.Main --es what {what}")
    time.sleep(1.5)


def bar(pkg):
    """What is going on, on the bar: a track, a timer, directions, a copy."""
    helper("music")
    home(pkg)
    shot("bar-music", 2.5)
    if tap("Clair de lune"):
        shot("bar-music-open", 1.5)
        key(4)
    for what, word in (("timer", "Pasta"), ("way", "250 m"), ("copy", "Copying")):
        helper(what)
        home(pkg)
        shot("bar-with-" + what, 2)
    w, h = size()
    shell(f"input swipe {int(w * .75)} {int(h * .932)} {int(w * .25)} {int(h * .932)} 200")
    shot("bar-next-page", 1.5)
    shell(f"input tap {w // 2} {int(h * .932)}")
    shot("bar-page-open", 1.5)
    key(4)
    home(pkg)
    swipe(.5, .7, .5, .25)
    shot("drawer-with-bar")
    home(pkg)
    print(shell("settings get secure enabled_notification_listeners"), flush=True)


def setup(pkg):
    home(pkg)
    shot("setup-welcome", 4)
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
    tap("Clock")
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
    shot("setup-after-access", 2)
    if find("Allow", exact=True):
        tap("Later", exact=True)
    if find("Show my events"):
        shot("setup-calendar")
        tap("Show my events")
    shot("home", 2.5)


def settings(pkg):
    for page in ("Home", "Appearance", "Drawer", "Focus", "Privacy"):
        if tap(page, 0):
            shot("page-" + page, 1.5)
            swipe(.5, .8, .5, .2)
            swipe(.5, .8, .5, .1)
            shot("page-" + page + "-end")
            key(4)


def walk(pkg, pages):
    notes()
    home(pkg)
    shot("home-notes", 2)
    if find("See you"):
        tap("See you")
        shot("message-in-place", 1.5)
        if find("Reply"):
            tap("Reply")
            shot("reply-bar", 1.5)
            key(4)
        key(4)
    home(pkg)
    for word in ("Timer", "Clock timer", "14:"):
        at = find(word)
        if at:
            shell(f"input tap {at[0]} {at[1]}")
            shot("bar-timer", 1.5)
            break
    home(pkg)
    swipe(.85, .31, .85, .31, 900)
    shot("sheet-home")
    if tap("Settings", 0):
        shot("settings-hub", 1.5)
        if pages:
            settings(pkg)
        key(4)
    home(pkg)
    swipe(.85, .31, .85, .31, 900)
    if tap("Edit", exact=True):
        shot("edit", 1.5)
        tap("Done")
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
    if tap("Phone", long=True):
        shot("sheet-app", 1.5)
        key(4)
    tap("Phone", 2)
    crashed("open an app")
    home(pkg)
    shot("home-after-app")
    w, h = size()
    shell(f"input motionevent DOWN {w - 12} {h // 2}")
    shell(f"input motionevent MOVE {w - 12} {h // 2 + 60}")
    shot("home-rail-held")
    shell(f"input motionevent UP {w - 12} {h // 2 + 60}")
    home(pkg)
    shot("home-after-rail", 1.5)
    bar(pkg)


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

PART = sys.argv[1]
R, D = "com.wander.mono", "com.wander.mono.debug"
for p in ("com.google.android.deskclock", "com.android.deskclock", "com.google.android.apps.messaging"):
    shell(f"pm grant {p} android.permission.POST_NOTIFICATIONS")


def turned():
    shell("settings put system accelerometer_rotation 0; settings put system user_rotation 1")
    home(R)
    shot("landscape", 3)
    shell("settings put system user_rotation 0")
    shell("wm size 1600x2560; wm density 240; settings put system user_rotation 1")
    time.sleep(4)
    home(R)
    shot("wide", 3)
    if tap("Search", 2):
        shell("input text ca")
        shot("wide-search")
        key(4), key(4), key(4)
    shell("settings put system user_rotation 0; wm size reset; wm density reset")
    time.sleep(3)


def looks():
    shell("cmd uimode night yes")
    home(R)
    shot("dark", 3)
    swipe(.5, .75, .5, .25)
    shot("dark-drawer")
    shell("settings put system font_scale 2.0")
    home(R)
    shot("font-200", 3)
    shell("settings put system font_scale 1.0; cmd uimode night no")


def first_run_turned():
    home(R)
    shell("settings put system accelerometer_rotation 0; settings put system user_rotation 1")
    shot("setup-landscape", 4)
    shell("wm size 1600x2560; wm density 240")
    time.sleep(4)
    home(R)
    shot("setup-wide", 3)
    shell("settings put system user_rotation 0; wm size reset; wm density reset")
    time.sleep(3)


def old():
    home(D)
    shot("old-welcome", 3)
    for n in range(8):
        for word in ("Add to home", "Continue", "Skip", "Start"):
            at = find(word)
            if at:
                for app in ("Phone", "Camera", "Contacts", "Calendar") if find("Contacts") else ():
                    a = find(app, exact=True)
                    shell(f"input tap {a[0]} {a[1]}") if a else None
                shell(f"input tap {at[0]} {at[1]}")
                time.sleep(1.2)
                break
        else:
            break
    shot("old-home", 2)


def install(apk):
    print(sh("install", "-r", "-g", f"apks/{apk}.apk"), flush=True)


if PART == "new":
    print("== the build that ships, from nothing", flush=True)
    install("new-release")
    install("helper")
    shell("logcat -b crash -c")
    clean(R)
    guard("first run turned", first_run_turned)
    guard("setup", lambda: setup(R))
    guard("walk", lambda: walk(R, pages=False))
    guard("turned", turned)
    guard("looks", looks)
else:
    print("== 0.8.2, then this one over it", flush=True)
    install("old-debug")
    install("helper")
    clean(D)
    guard("old", old)
    problems.clear()
    install("new-debug")
    shell("logcat -b crash -c")
    shell(f"cmd notification allow_listener {D}/com.wander.mono.core.notifications.MonoNotificationListener")
    guard("upgraded", lambda: (home(D), shot("upgraded", 3), walk(D, pages=False)))

print("== errors Mono logged", flush=True)
print("\n".join(l for l in sh("logcat", "-d", "-v", "brief", "*:E").splitlines()
                if "wander" in l.lower() and "SurfaceFlinger" not in l)[:4000])
print("PROBLEMS:", problems, flush=True)
sys.exit(1 if any(p.startswith("crash") for p in problems) else 0)

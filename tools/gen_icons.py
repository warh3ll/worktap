#!/usr/bin/env python3
"""Regenerate AppIcons.kt from three open-source icon sets.

  npm pack @phosphor-icons/core @uixicons/icons-solid @uixicons/icons @mdi/svg
  for f in *.tgz; do mkdir -p "${f%%-[0-9]*}" && tar xzf "$f" -C "${f%%-[0-9]*}"; done
  python3 tools/gen_icons.py \\
      phosphor-icons-core/package/assets/fill \\
      uixicons-icons-solid/package/svg/solid \\
      uixicons-icons/package/icons.search.json \\
      mdi-svg/package/svg \\
      app/src/main/java/io/github/warh3ll/workoutpad/ui/AppIcons.kt

Sources (licences in the repo root, ICONS-LICENSE-*.txt):
  ph   Phosphor Icons, fill weight (MIT)       https://phosphoricons.com
  uix  UIX Icons, Solid style (MIT)            https://uixicons.com
  mdi  Material Design Icons (Apache 2.0)      https://pictogrammers.com

Edit WORKOUT / UI below to add icons. A workout icon is (source, name, label, keywords).
Its stored key is the Phosphor name as-is (so workouts saved before UIX was added keep
their icon) or "uix:<name>" / "mdi:<name>". Never rename a key: saved workouts point at it.
The list order is the picker order, and the first entry is the fallback for unknown keys.

Search matches the label, the icon name, the keywords here and, for UIX icons, the tags
and synonyms from UIX's icons.search.json. Only single-<path> icons are supported.
"""
import json, pathlib, re, sys

WORKOUT = [  # (source, name, label, extra search keywords)
    ("ph", "barbell", "Weights", "barbell lifting strength"),
    # Free weights
    ("uix", "barbell-loaded", "Loaded barbell", "plates powerlifting olympic"),
    ("uix", "bumper-plates-stack", "Weight plates", "discs bumper olympic"),
    ("uix", "weight-set", "Weight set", "barbell plates"),
    ("uix", "dumbbell", "Dumbbell", "dumbbells free weights"),
    ("uix", "dumbbell-pair", "Dumbbell rack", "dumbbells free weights"),
    ("uix", "dumbbell-adjustable", "Adjustable dumbbell", "dumbbells free weights"),
    ("mdi", "kettlebell", "Kettlebell", "kettlebells kb swing snatch"),
    ("uix", "ankle-weights", "Ankle weights", "wrist weights"),
    ("uix", "weight-hanging", "Hanging weight", "dip belt weighted"),
    # Lifts
    ("uix", "bench-press", "Bench press", "chest barbell press"),
    ("uix", "squat-lift", "Squat", "back squat barbell legs"),
    ("uix", "front-rack", "Front squat", "clean barbell legs"),
    ("uix", "powerlifter", "Powerlifting", "deadlift squat bench barbell strength"),
    ("uix", "weightlifter", "Weightlifting", "olympic snatch clean jerk overhead"),
    ("uix", "arnold-press", "Shoulder press", "arnold overhead military press dumbbell shoulders"),
    ("uix", "farmers-walk", "Farmer's walk", "farmers carry strongman grip"),
    ("uix", "sled-pulling", "Sled", "push pull prowler conditioning strongman"),
    ("uix", "training-tire", "Tire flip", "tyre tire strongman"),
    ("uix", "sledgehammer", "Sledgehammer", "hammer tire conditioning"),
    # Benches, racks and machines
    ("uix", "weight-bench", "Flat bench", "weight bench"),
    ("uix", "adjustable-bench", "Incline bench", "adjustable"),
    ("uix", "decline-bench", "Decline bench", "situp sit up abs crunch"),
    ("uix", "hyperextension-bench", "Back extension", "hyperextension lower back roman chair glute ham"),
    ("uix", "squat-rack", "Squat rack", "power rack cage"),
    ("uix", "cable-machine", "Cable machine", "pulley tower functional trainer"),
    ("uix", "cable-crossover", "Cable crossover", "fly flyes chest pulley"),
    ("uix", "lat-pulldown", "Lat pulldown", "back lats cable machine"),
    ("uix", "leg-curl", "Leg curl", "hamstrings machine"),
    ("uix", "leg-extension", "Leg extension", "quads quadriceps machine"),
    ("uix", "chin-up", "Pull-up", "pullup pullups chinup bar back"),
    ("uix", "gymnastic-rings", "Rings", "gymnastics calisthenics dips muscle up"),
    ("uix", "suspension-trainer", "Suspension trainer", "trx straps"),
    ("uix", "pilates-reformer", "Reformer", "pilates machine"),
    # Cardio machines and conditioning
    ("uix", "treadmill", "Treadmill", "running machine cardio"),
    ("uix", "treadmill-incline", "Incline walk", "treadmill hill walking cardio"),
    ("uix", "air-bike", "Air bike", "assault fan echo bike cardio"),
    ("uix", "aerobic-step", "Step", "aerobic step platform stepper"),
    ("uix", "plyo-box", "Plyo box", "plyometric"),
    ("uix", "box-jump", "Box jump", "plyometric plyo"),
    ("uix", "person-jumping", "Jumping jacks", "star jump plyometric"),
    ("uix", "jump-rope", "Jump rope", "skipping double unders cardio"),
    ("uix", "medicine-ball-slam", "Ball slam", "medicine ball slam wall ball"),
    ("uix", "stability-ball", "Exercise ball", "stability swiss balance core"),
    ("uix", "elastic-band", "Resistance band", "mini loop elastic"),
    ("uix", "mini-trampoline", "Trampoline", "rebounder"),
    # Body, mobility and recovery
    ("uix", "full-body-workout", "Full body", "circuit calisthenics bodyweight"),
    ("uix", "core-muscles", "Core", "abs abdominals six pack crunch"),
    ("uix", "muscle", "Arms", "biceps triceps curl flex arm day"),
    ("uix", "warm-up-stretch", "Warm-up", "warmup activation"),
    ("uix", "stretch-break", "Mobility", "stretching flexibility"),
    ("uix", "foam-roller", "Foam roller", "recovery mobility rolling"),
    ("uix", "sports-massage", "Massage gun", "percussion recovery theragun"),
    ("uix", "yoga-mat", "Yoga mat", "pilates floor"),
    ("uix", "meditation", "Meditation", "mindfulness breathing calm"),
    ("uix", "cold-plunge-tub", "Ice bath", "cold plunge recovery"),
    ("uix", "weight-cut-sauna", "Sauna", "heat steam recovery"),
    # Places and classes
    ("uix", "fitness-center", "Gym", "fitness center session"),
    ("uix", "home-gym", "Home gym", "home"),
    ("uix", "outdoor-gym", "Outdoor gym", "park calisthenics street"),
    ("uix", "gym-bag", "Gym bag", "bag"),
    ("uix", "aerobics", "Aerobics", "group class"),
    ("uix", "aqua-aerobics", "Aqua aerobics", "water aqua fit pool class"),
    ("uix", "dancing", "Dance", "zumba dancing"),
    # Combat sports
    ("ph", "boxing-glove", "Boxing", "glove punch"),
    ("uix", "boxer-jab", "Boxer", "boxing punch jab shadow mitts"),
    ("uix", "boxing-gym", "Boxing ring", "sparring"),
    ("uix", "kickboxer", "Kickboxing", "muay thai kick"),
    ("uix", "karateka", "Karate", "martial arts"),
    ("uix", "judoka", "Judo", "martial arts gi"),
    ("uix", "martial-arts", "Martial arts", "mma kung fu"),
    ("uix", "taekwondo-kick", "Taekwondo", "kick tkd"),
    ("uix", "wrestler", "Wrestling", "grappling bjj jiu jitsu"),
    ("uix", "fencer-lunge", "Fencing", "sword epee foil sabre"),
    ("ph", "hand-fist", "Fist", "punch fight strength"),
    # Running, cycling, water, outdoors
    ("ph", "person-simple-run", "Run", "running jog jogging cardio"),
    ("uix", "sprint", "Sprint", "sprints intervals hiit running"),
    ("uix", "trail-running", "Trail run", "running"),
    ("uix", "marathon", "Marathon", "race long run"),
    ("ph", "person-simple-walk", "Walk", "walking"),
    ("ph", "person-simple-hike", "Hike", "hiking trail outdoors"),
    ("ph", "person-simple-bike", "Cycling", "bike spin"),
    ("ph", "bicycle", "Bike", "bicycle cycling"),
    ("ph", "person-simple-swim", "Swim", "swimming laps"),
    ("ph", "swimming-pool", "Pool", "swimming laps"),
    ("uix", "swimmer-freestyle", "Freestyle", "swim swimming crawl front"),
    ("uix", "swimmer-backstroke", "Backstroke", "swim swimming"),
    ("uix", "swimmer-breaststroke", "Breaststroke", "swim swimming"),
    ("uix", "swimmer-butterfly", "Butterfly", "swim swimming fly"),
    ("ph", "boat", "Rowing", "row rower erg canoe"),
    ("uix", "kayak", "Kayak", "paddle canoe"),
    ("uix", "paddleboard", "Paddleboard", "sup stand up paddle"),
    ("ph", "mountains", "Climb", "climbing mountain hiking outdoors"),
    ("uix", "boulderer", "Bouldering", "climbing climb"),
    ("uix", "climbing-hold", "Climbing wall", "holds bouldering indoor climbing"),
    ("uix", "cross-country-skis", "Cross-country ski", "nordic skiing"),
    ("ph", "person-simple-ski", "Ski", "skiing snow downhill"),
    ("ph", "person-simple-snowboard", "Snowboard", "snowboarding snow"),
    ("uix", "speed-skater", "Skating", "ice skate speed"),
    # Mind and body
    ("ph", "person-simple-tai-chi", "Yoga", "tai chi balance"),
    ("ph", "yin-yang", "Balance", "meditation mindfulness"),
    ("ph", "person-arms-spread", "Stretch", "stretching mobility"),
    # Ball and other sports
    ("ph", "basketball", "Basketball", "ball"),
    ("ph", "soccer-ball", "Football", "soccer ball"),
    ("ph", "tennis-ball", "Tennis", "ball"),
    ("ph", "volleyball", "Volleyball", "ball"),
    ("ph", "football", "American football", "nfl ball"),
    ("ph", "baseball", "Baseball", "ball"),
    ("ph", "golf", "Golf", "ball"),
    ("ph", "disc", "Disc", "frisbee disc golf ultimate"),
    ("ph", "racquet", "Racquet", "badminton squash padel tennis"),
    ("ph", "person-simple-throw", "Throw", "throwing shot put discus javelin"),
    ("ph", "bowling-ball", "Bowling", "ball"),
    ("ph", "horse", "Riding", "horse equestrian"),
    # Generic
    ("ph", "heartbeat", "Cardio", "heart rate pulse"),
    ("ph", "heart-straight", "Heart", "health"),
    ("ph", "timer", "Timer", "stopwatch intervals hiit tabata emom"),
    ("ph", "stairs", "Stairs", "stair climber stairmaster stepmill steps"),
    ("ph", "footprints", "Footprints", "steps walking"),
    ("ph", "sneaker-move", "Sneaker run", "shoe running"),
    ("ph", "sneaker", "Sneaker", "shoe trainers"),
    ("ph", "waves", "Waves", "water surf"),
    ("ph", "flame", "Burn", "calories fire hiit"),
    ("ph", "lightning", "Power", "energy explosive"),
    ("ph", "target", "Target", "goal"),
    ("ph", "trophy", "Trophy", "win competition"),
    ("ph", "medal", "Medal", "race award"),
]
UI = ["plus", "pencil-simple", "arrow-left", "arrow-up", "arrow-down", "magnifying-glass", "x-circle"]

# Tags so common in the gym part of UIX that they only add noise to search results.
STOP = {"gym", "equipment", "fitness", "exercise", "exercises", "workout", "training", "sport",
        "sports", "move", "and", "or", "the", "a", "of", "for", "with", "to", "in", "on"}


def words(text: str) -> list[str]:
    return re.sub(r"[^a-z0-9]+", " ", text.lower()).split()


def kt(s: str) -> str:
    """A Kotlin string literal."""
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'


def parse_svg(path: pathlib.Path) -> tuple[float, bool, str]:
    """(viewport size, even-odd fill, path data) of a square single-<path> SVG."""
    svg = path.read_text(encoding="utf-8")
    vb = re.search(r'viewBox="0 0 (\S+) (\S+)"', svg)
    assert vb and vb[1] == vb[2], f"{path.name}: expected a square viewBox from 0 0"
    body = re.sub(r'<rect width="256" height="256" fill="none"\s*/>', "", svg)  # Phosphor's empty frame
    tags = re.findall(r"<(\w+)", body)
    assert tags == ["svg", "path"], f"{path.name}: expected a single <path>, got {tags}"
    assert not re.search(r"transform|stroke=|opacity", body), f"{path.name}: unsupported attribute"
    d = re.search(r'<path[^>]*\sd="([^"]+)"', body)[1]
    return float(vb[1]), 'fill-rule="evenodd"' in body, d


def main(ph_dir: str, uix_dir: str, uix_search: str, mdi_dir: str, out: str) -> None:
    dirs = {"ph": pathlib.Path(ph_dir), "uix": pathlib.Path(uix_dir), "mdi": pathlib.Path(mdi_dir)}
    suffix = {"ph": "-fill.svg", "uix": ".svg", "mdi": ".svg"}
    uix_meta = {i["name"]: i for i in json.loads(pathlib.Path(uix_search).read_text(encoding="utf-8"))}

    def icon(source: str, name: str, label: str, extra: str) -> str:
        key = name if source == "ph" else f"{source}:{name}"
        size, even_odd, d = parse_svg(dirs[source] / f"{name}{suffix[source]}")
        meta = uix_meta.get(name, {}) if source == "uix" else {}
        seen = set(words(label)) | set(words(name))
        keywords = []
        for w in words(" ".join([extra, *meta.get("tags", []), *meta.get("synonyms", [])])):
            if w not in seen and w not in STOP and len(w) > 1:
                seen.add(w)
                keywords.append(w)
        size_kt = f"{size:g}f"
        return f"AppIcon({kt(key)}, {kt(label)}, {kt(' '.join(keywords))}, {size_kt}, {str(even_odd).lower()}, {kt(d)})"

    keys = [n if s == "ph" else f"{s}:{n}" for s, n, _, _ in WORKOUT]
    dupes = {k for k in keys if keys.count(k) > 1}
    assert not dupes, f"duplicate icons: {dupes}"

    lines = [
        "// GENERATED by tools/gen_icons.py -- edit the lists there, not this file.",
        "// Phosphor Icons (MIT) (c) 2023 Phosphor Icons. UIX Icons (MIT) (c) 2026 Rakib Shekh.",
        "// Material Design Icons (Apache 2.0) Pictogrammers. Licences: ICONS-LICENSE-*.txt",
        "package io.github.warh3ll.workoutpad.ui",
        "",
        "object AppIcons {",
        "    /** Icons a workout can use, in picker order. The first is the fallback for unknown keys. */",
        "    val workout: List<AppIcon> = listOf(",
    ]
    lines += [f"        {icon(*w)}," for w in WORKOUT]
    lines += [
        "    )",
        "    private val byKey = workout.associateBy { it.key }",
        "    fun workoutIcon(key: String): AppIcon = byKey[key] ?: workout.first()",
        "",
    ]
    for n in UI:
        camel = "".join(p.capitalize() for p in n.split("-"))
        lines.append(f"    val {camel} = {icon('ph', n, n, '')}")
    lines.append("}")
    pathlib.Path(out).write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"{len(WORKOUT)} workout icons, {len(UI)} UI icons -> {out}")


if __name__ == "__main__":
    main(*sys.argv[1:6])

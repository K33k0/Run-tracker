# RunZone changelog

## v1.8.0

- Release notes and the README now describe account sync as it works in public releases: Smashrun and Runalyze connect from the app, and Strava is not available yet. The v1.4.0 note is corrected.
- Miles: choose kilometres or miles in Settings → During a run. Distances, paces, splits, spoken split announcements, distance targets, auto-pause pace and share cards all follow your choice. Recordings are still stored the same way, so you can switch back and forth.
- Live stats in the run notification: time, distance, current pace and heart rate, updated every few seconds, so you can check them from the lock screen.
- Finishing from the notification now needs a second tap within 5 seconds, so a stray touch in a pocket can't end your run.
- Music and podcasts duck while splits are announced, so you can hear them.
- If GPS hasn't found you yet when you tap Start, RunZone waits for it and starts the run as soon as it's ready, or you can start anyway.
- The run list opens instantly, even with a long history, and saving a run no longer freezes the screen.
- TalkBack: map zoom and Fit buttons are labelled, each stat is read as one item, a missing heart rate is announced, and buttons are announced as buttons.

## v1.7.0

- Automatic backups: pick a folder once in Settings → Your data, and RunZone saves a backup there after new runs and HRV checks. One file per day, the last 7 days kept, and they stay put even if the app is uninstalled. "Back up now" is there too.

## v1.6.0

- New full-screen share editor: the card fills the screen, with Shape, Background, Stats and Text tabs along the bottom.
- Place your photo: drag to move it, pinch to zoom and twist to rotate. Reset puts it back.
- Choose which stats go on your card (up to six) and whether to show the highlight line.
- Removed the Wynne card style.

## v1.5.0

- Share cards: use your own photo as the background, and add your own text with a choice of font, colour, highlight style, alignment and size. Drag the text on the preview to place it.
- New Wynne card style in the For The Wynne colours.
- Branding: RunZone is now shown as made by For The Wynne. Settings → About links to the website, privacy notice, support email and Ko-fi.

## v1.4.1

- Every chart in a run's details now has a short "What this means" note: what the graph shows, whether this run looked good, and one thing to try next time. That covers heart rate, efficiency, pace, time in zone, stride, heart-rate variability and recovery.

## v1.4.0

- New Analytics tab: your fitness, fatigue, form and training trends now have a screen of their own, so History is just your list of runs.
- Run details are easier to get around: each section can be collapsed, so there's much less scrolling.
- Auto-pause now kicks in after you've been stopped for 5 seconds.
- Connect Smashrun (sign in) and Runalyze (personal API token) straight from the app, and your runs upload to them. Strava sync is only in personal builds, not public releases.
- Saved FIT exports are named after the run, for example "RunZone - 29112026T0745.fit".

## v1.3.1

- "How it went" at the top of each run: a plain-English read of your pacing, hills, time in zone, heart-rate drift, effort from heart-rate variability, recovery and cadence, so the graphs are easier to make sense of.

## v1.3.0

- Share a run as an image: your route drawn on a clean card with distance, time, pace, heart rate and the best analysis figures, plus a highlight such as your fastest 5 km in the run. Choose Post, Story or Square, and a Night, Lime or Dawn style. Share straight to any app or save to Photos.
- Tidy the Distance target row in Settings.

## v1.2.9

- Training load and readiness: every run with heart rate gets a load score. The run list shows fitness, fatigue and form over 12 weeks, with a daily verdict (Fresh, Balanced, Building, Take it easy or Overreaching). The run screen shows today's verdict.
- Morning HRV check: 2 minutes lying still with your strap on. It measures resting HRV and heart rate, and readiness compares each morning with your last week.
- Zone suggestions: RunZone finds your maximum heart rate from your runs, and your aerobic threshold from steady runs where possible, then suggests zone boundaries you can apply in one tap. Maximum and resting heart rate can also be set by hand.
- Charts are interactive: drag to read values, pinch to zoom, double-tap to reset.
- Back up all runs, HRV checks and training settings to one file, and restore them on any phone. Account sign-ins are never included.
- Redesigned Settings, grouped into Your heart, During a run, Auto-pause, Your data, Sensor & phone, and About, with on/off switches beside each option.

## v1.2.8

- Fix zone beeps sounding doubled while music is playing.
- New run analysis on each run's detail page: metres per heartbeat, grade-adjusted pace (overall, per kilometre, and charted with elevation), rolling 60-second efficiency, aerobic decoupling, time in zone, cadence and estimated step length, heart-rate variability (RMSSD and DFA α1) during steady effort, and best efforts within the run.
- Record heart rate for 2 minutes after finishing while the sensor stays connected, and show heart-rate recovery at 1 and 2 minutes.
- Compare runs on the same route: grade-adjusted pace and efficiency for every run of that course.
- Trends on the run list: weekly distance, and efficiency, grade-adjusted pace and decoupling across your last 12 weeks.

## v1.2.7

- Pause, resume, or finish and save a run from its notification, including on the lock screen.
- Delete runs from their detail page. Copies already uploaded to Smashrun, Strava, or Runalyze are kept there.
- Keep distance, duration, and pace on screen during a run without scrolling.
- Show current pace over the last 30 seconds alongside average pace.
- Buzz and announce each kilometre with its split time. Turn this off in Settings.
- Show long runs as hours, minutes, and seconds in the run list.

## v1.2.6

- Automatically save the run in progress every 30 seconds. If RunZone is closed unexpectedly, the next launch offers to keep or discard the unfinished run.
- Save battery by checking for zone beeps only while a run is recording with zone beeps turned on.
- Show the same default heart-rate zone in Settings and on the run screen.

## v1.2.5

- Save, share, and sync runs as FIT files for Smashrun, Strava, and Runalyze.
- Include automatic kilometre laps, GPS speed, active and elapsed time, estimated moving time, and elevation gain and loss when data is available.
- Record pause and resume times directly on new runs.
- Record cadence from compatible phone step sensors and beat-to-beat intervals from compatible Bluetooth heart-rate straps.

## v1.2.4

- Ask for missing location, Nearby devices, and notification permissions when RunZone opens, where supported by Android. RunZone accepts approximate location if you choose it.
- Match Smashrun’s public-client callback to the active sign-in even when the response omits OAuth state, as long as the callback includes the matching attempt identifier.
- Show specific messages for expired, declined, or mismatched Smashrun sign-ins and missing upload permission.

# Fight Caves Performance Tracker

A RuneLite plugin designed for Old School RuneScape Fight Caves speedrunning and performance analysis.

## Features

- Live cumulative idle tick tracking.
- Individual wave times and idle tick counts.
- Total elapsed time and idle time.
- Support for Sulphur blades and Ascension crossbows.
- Configurable target split times.
- Ahead-of-pace and behind-pace comparisons.
- Clipboard export of run statistics.
- Automatic local saving of run statistics.
- Dedicated Fight Caves sidebar with a Tz-Kih icon.

## Default Target Splits

| Wave | Target Time |
|------|-------------|
| 7    | 1:00        |
| 15   | 2:30        |
| 31   | 6:40        |
| 46   | 11:35       |
| 53   | 14:20       |
| 61   | 18:00       |

All target times can be customized through the plugin configuration.

## Usage

Enable the plugin and open the Fight Caves Performance Tracker sidebar. Statistics will populate automatically upon entering the Fight Caves and starting a run.

Use the Copy Run Statistics button to copy your recorded wave times and idle tick statistics to your clipboard.

## Automatic Run Exports

Enable Save Wave Times and select TEXT as the file type to automatically save detailed run statistics.

Run statistics are stored locally under:

`%USERPROFILE%\.runelite\plugin-data\fight-caves-performance-tracker`

## Known Limitations

Idle tick tracking is based on observed attack animations and weapon cooldowns. Certain attack styles, animations, and combat situations may affect its accuracy.

Please report incorrect tracking or unsupported weapons through GitHub Issues.

## Credits

Developed and maintained by Shhhaloe.

This project is based on the original [Inferno Stats](https://github.com/InfernoStats/InfernoStats) plugin.

Credit goes to the original Inferno Stats developers and contributors for the foundational wave tracking, timing, and idle tick tracking functionality.

## License

Distributed under the BSD 2-Clause License. Original copyright and license notices are retained in the LICENSE file.
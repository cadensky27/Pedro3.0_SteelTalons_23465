# Match and Auto Card

Use the exact OpMode shown on the Driver Station. Each left/right variant is a separate OpMode.

| OpMode family | Start | Match sequence |
|---|---|---|
| Primary-Shoot-Park Left / Right | Primary | Shoot preloads, then park. |
| Alternate-Shoot-Park Left / Right | Alternate | Shoot preloads, then park. |
| Alternate-Hold-Park Left / Right | Alternate | Wait, then park. |
| Garden-Hold-Park Left / Right | Garden | Wait, then park. |

Both Two Cycle routines are disabled in this revision. Confirm the routine, start, and park side with your alliance partner before Init.

| Named pose | X (in) | Y (in) | Robot-front heading |
|---|---:|---:|---:|
| Primary start | 58 | 8 | 90° |
| Alternate start | 59 | 133 | 270° |
| Garden start | 21 | 132 | 90° |
| Park Left | 9 | 122.5 | 0° |
| Park Right | 9 | 92 | 0° |

Coordinates follow the Red-authored frame in [FieldLibrary](../navigation/FieldLibrary.java). After Auto, check for AUTO HANDOFF in TeleOp. Without handoff, TeleOp uses Primary.

- Field-tested Auto: ____________________
- Fallback choice: ____________________

# REV troubleshooting
| Symptom | What to check |
| --- | --- |
| REV mode unavailable | Confirm the combined APK is on the Robot Controller and look for the REV prefix |
| Robot drives but saved alignment is unavailable | Verify Pinpoint, Pedro status and a trusted initial pose or REV Auto handoff |
| Driver perspective feels wrong | Check robot orientation, then use Options + right stick click to force robot-centric for the run |
| Feeder will not run forward | Check shooter enable, CR-servo mapping and RPM if the optional interlock is enabled |
| Flower arms stay still | Check FLOWER_ARM, both servo mappings and four calibrated, distinct endpoints per side pair |
| Shot or park heads the wrong way | Verify the REV routine, physical start orientation, and live Pinpoint signs |

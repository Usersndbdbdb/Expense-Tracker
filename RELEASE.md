# TJ Finance — Release Instructions

## Building Release Artifacts

To generate a signed or unsigned release APK/AAB:

```bash
# Debug Build
.\gradlew.bat assembleDebug

# Release Build
.\gradlew.bat assembleRelease
```

Output location:
`app/build/outputs/apk/release/app-release-unsigned.apk`

## Production Checklist
1. All unit tests pass (`.\gradlew.bat testDebugUnitTest`).
2. Release build succeeds (`.\gradlew.bat assembleRelease`).
3. Database migrations validated (Migrations 1->2, 2->3, 3->4).
4. Zero network permissions in `AndroidManifest.xml`.

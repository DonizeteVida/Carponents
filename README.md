# Automotive Components

## Setup
Assuming your PATH contains the emulator:
```bash
PATH=$PATH:$HOME/Android/Sdk/emulator
```

You can start the normal Automotive emulator:
```bash
emulator -avd Automotive -writable-system
```

Now, you mount your device as Read-Write:
```bash
adb root
adb remount -R
adb wait-for-device root
adb remount -R
```

If everything succeeded correctly, you now can write to protected partitions:
```bash
adb shell "echo Hello World > /product/test.txt"
```
```bash
adb shell "cat /product/test.txt"
```

Now that you are sure you can change the protected filesystem, lets make our own APK a priv-app:
```bash
adb push app-debug.apk /product/priv-app/MyOwnApk/MyOwnApk.apk
```

If you use a **priv-app** permission declared in your manifest, your device won't reboot anymore.
In this case, you need to upload an XML containing which permissions you want to be granted.
```bash
adb push docs/com.automotive.components.xml /product/etc/permissions/
```

Then, you can reboot your device:
```bash
adb reboot
```
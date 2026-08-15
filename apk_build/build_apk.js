const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const SDK = 'C:\\Users\\leroy\\AppData\\Local\\Android\\Sdk';
const BUILD_TOOLS = path.join(SDK, 'build-tools', '36.1.0');
const PLATFORM_JAR = path.join(SDK, 'platforms', 'android-34', 'android.jar');

console.log('1. Copying latest index.html and intro video to assets...');
fs.copyFileSync('index.html', 'apk_build/assets/index.html');
if (fs.existsSync('intro_splash.mp4')) {
    fs.copyFileSync('intro_splash.mp4', 'apk_build/assets/intro_splash.mp4');
}

console.log('2. Compiling Java sources with javac...');
execSync(`javac --release 8 -cp "${PLATFORM_JAR}" -d apk_build/bin/classes apk_build/gen/com/goatplayer/pro/R.java apk_build/src/com/goatplayer/pro/MainActivity.java`, { stdio: 'inherit' });

console.log('3. Generating DEX with d8...');
execSync(`cmd.exe /c "${path.join(BUILD_TOOLS, 'd8.bat')} --min-api 21 --output apk_build/bin --lib ${PLATFORM_JAR} apk_build/bin/classes/com/goatplayer/pro/*.class"`, { stdio: 'inherit' });

console.log('4. Packaging resources and assets with aapt...');
const unsignedApk = 'apk_build/bin/GoatPlayerPRO.unsigned.apk';
if (fs.existsSync(unsignedApk)) fs.unlinkSync(unsignedApk);
execSync(`"${path.join(BUILD_TOOLS, 'aapt.exe')}" package -f -M apk_build/AndroidManifest.xml -S apk_build/res -A apk_build/assets -I "${PLATFORM_JAR}" -F "${unsignedApk}" apk_build/bin`, { stdio: 'inherit' });

console.log('5. Optimizing with zipalign...');
const alignedApk = 'apk_build/bin/GoatPlayerPRO.aligned.apk';
if (fs.existsSync(alignedApk)) fs.unlinkSync(alignedApk);
execSync(`"${path.join(BUILD_TOOLS, 'zipalign.exe')}" -f -p 4 "${unsignedApk}" "${alignedApk}"`, { stdio: 'inherit' });

console.log('6. Signing APK with apksigner (v1 + v2 + v3)...');
const releaseApk = 'GoatPlayerPRO.apk';
if (fs.existsSync(releaseApk)) fs.unlinkSync(releaseApk);
execSync(`cmd.exe /c "${path.join(BUILD_TOOLS, 'apksigner.bat')} sign --ks apk_build/goatplayer_release.keystore --ks-pass pass:goatplayerpro123 --key-pass pass:goatplayerpro123 --ks-key-alias goatplayer --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --out ${releaseApk} ${alignedApk}"`, { stdio: 'inherit' });

console.log('7. Verifying APK signature...');
execSync(`cmd.exe /c "${path.join(BUILD_TOOLS, 'apksigner.bat')} verify --verbose ${releaseApk}"`, { stdio: 'inherit' });

console.log('SUCCESS: GoatPlayerPRO.apk built, scaled, signed, and verified!');

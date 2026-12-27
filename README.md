[![Release](https://jitpack.io/v/umjammer/rococoa.svg)](https://jitpack.io/#umjammer/rococoa)
[![Java CI](https://github.com/umjammer/rococoa/actions/workflows/maven.yml/badge.svg)](https://github.com/umjammer/rococoa/actions/workflows/maven.yml)
[![CodeQL](https://github.com/umjammer/rococoa/actions/workflows/codeql-analysis.yml/badge.svg)](https://github.com/umjammer/rococoa/actions/workflows/codeql-analysis.yml)
![Java](https://img.shields.io/badge/Java-17-b07219)

# Rococoa

<img alt="rococoa" src="duke_rococoa.png" width="200" />

 Rococoa is a generic Java binding to the Mac Objective-C object system. It 
allows the creation and use of Objective-C objects in Java, and the 
implementation of Objective-C interfaces in Java.

### Limitation

* ~~obj-c class's method call with float argument doesn't work~~ works
  * ~~[the reason](https://github.com/java-native-access/jna/issues/463#issuecomment-1286015013)~~ → actually https://github.com/java-native-access/jna/issues/1476#issuecomment-1292804072
  * https://www.mikeash.com/pyblog/objc_msgsends-new-prototype.html
* ~~obj-c block~~ **now obj-c block works!**
* methods that are variadic in obj-c (e.g. `stringWithFormat:`) work, declare them with java varargs
  * ⚠️ don't declare a method with java varargs if it is not variadic in obj-c, the calling convention is different

## Install

 * https://jitpack.io/#umjammer/rococoa

## Usage

### How To

* [Basics](rococoa-core/readme.md#How-To)
* [CIFilter Java2D BufferedImageOp](rococoa-contrib/src/test/java/org/rococoa/cocoa/coreimage/CoreImageTest.java)
* [CoreML](rococoa-contrib/src/test/java/org/rococoa/cocoa/coreml/CoreMLTest.java)
* [iTunes Library](https://github.com/umjammer/vavi-sound-sandbox/tree/master/src/main/java/vavix/rococoa/ituneslibrary)
* [AudioUnit Java MIDI SPI synthesizer](https://github.com/umjammer/vavi-sound-sandbox/tree/master/src/main/java/vavi/sound/midi/rococoa)
* [CoreMidi Java MIDI SPI](https://github.com/umjammer/osxmidi4j)
* [AVSpeechSynthesizer Java Speech API](https://github.com/umjammer/vavi-speech2/tree/master/src/main/java/vavi/speech/rococoa/jsapi2)
* [HEIF/AVIF Java ImageIO SPI](https://github.com/umjammer/vavi-image-sandbox/tree/master/src/main/java/vavix/imageio/rococoa)
* [MTLibrary](https://github.com/umjammer/vavi-apps-padsynth/tree/main/src/main/java/vavix/rococoa/multitouch)
* [KeyChain Java crypto Keystore SPI](https://github.com/umjammer/vavi-crypto-sandbox/tree/1.0.2/src/main/java/vavix/rococoa/keychain)
* [Vision Detecting Human Body Poses in Images](rococoa-contrib/src/test/java/org/rococoa/cocoa/vision/VisionTest.java)
* [AudioUnit Manager GUI](https://github.com/umjammer/vavi-sound-sandbox/tree/master/src/samples/java/audiounit) 🎖️

## References

* https://github.com/ibinti/bugvm
* https://gitlab.com/axet/apple
* https://github.com/multi-os-engine/moe-mac-core
* https://github.com/dthommes/jcocoa
* https://github.com/allertonm/Couverjure
* https://github.com/shannah/Java-Objective-C-Bridge (minecraft uses)
* gamepad
  * http://eleccelerator.com/wiki/index.php?title=DualShock_4
  * https://github.com/born2snipe/gamepad4j/blob/master/gamepad4j-desktop/src/main/c/macos/Gamepad_macosx.c
  * back port [hidapi](https://github.com/libusb/hidapi) mac part
* objc-block
  * https://github.com/nativelibs4java/BridJ/
  * http://cocoawithlove.com/2009/10/how-blocks-are-implemented-and.html
  * http://www.opensource.apple.com/source/libclosure/libclosure-38/BlockImplementation.txt
  * https://clang.llvm.org/docs/Block-ABI-Apple.html
  * https://github.com/ronaldoussoren/pyobjc/blob/77b98382e52818690449111cd2e23cd469b53cf5/pyobjc-core/Modules/objc/block_support.m
    * `PyObjCFFI_MakeBlockFunction`
  * https://docs.rs/block/latest/block/
  * https://github.com/mikeash/MABlockClosure
  * https://github.com/PsychoH13/C-ObjC-Blocks
  * alternative
    * https://developer.apple.com/library/archive/documentation/Cocoa/Conceptual/ProgrammingWithObjectiveC/CustomizingExistingClasses/CustomizingExistingClasses.html
  * https://wiki.openjdk.org/display/MacOSXPort/ObjC+Memory+Management+and+JNI
* widget
  * https://github.com/gao-sun/eul

## TODO

* ~~NSUrl tags (wip)~~
* ~~obj-block (wip)~~
  * ~~how about panama?~~ ... no
* ~~CIFilter~~ (done)
  * ~~CGImage fails around density related~~ ... because of jna arm64 gritch 
  * ~~tall free bridging?~~ none
* ~~`cglib` is mostly [suspended](https://github.com/cglib/cglib#readme)~~
   * ~~`cglib` recommends [ByteBuddy](https://bytebuddy.net/) that is based on `asm` same as the `cglib`~~ (done)
   * cache classes (ByteBuddy)
* ~~clean up logging~~
* ~~native library loading~~
  * ~~https://github.com/scijava/native-lib-loader~~
  * ~~i don't like to locate `librococoa.dylib` at `src/main/resources` for jitpack~~
    * ~~copy to like `src/main/native-resource` (on only local not ci)~~
    * ~~include it in jar-plugin (on jitpack)~~
    * ~~OR set it as asset on github actions~~ 🎯
    * ~~retrieve the asset by ant task?~~ 
* ~~dynamic method creation~~
  * ~~invokedinamic?~~
  * ~~ByteBuddy's method interception???~~
  * no need ... jna can call with any number of arguments (<= 256) without `invoking-method` option
* ~~CGController~~
  * ~~https://stackoverflow.com/a/65999820~~
  * ~~works on 14.3.1~~ →  [vavi-awt-joystick](https://github.com/umjammer/vavi-awt-joystick)
  * ~~using block? avoidable?~~
* activate application
  * https://developer.apple.com/documentation/appkit/nsrunningapplication?language=objc
* separate same parts of jna-platform (like jna-platform-extended)
* deprecate rococoa-contrib
* ~~selector and java method binding for notification~~
* exception in callback method cannot be shown as reason, shown as "Exception calling method for selector foo:"
  * `OCInvocationCallbacks.java:170`
  * ~~\[upstream] git:0198612 Logging.~~
* ~~hide CLASS, _Class~~
* ~~\[upstream] Fix #50. Pass method to determine vararg call.~~
* ~~rule changing -> add getObjcClass method~~
* ~~cgimage color~~

----

# Original

## Fair Warning

Rococoa is very much work in progress. Much is subject to change. A lot isn't
good enough not to change. But given the recent deprecation of the Java-Cocoa 
bridge, it's the best I've got. Just mind your head. And please give
[feedback](https://rococoa.dev.java.net/servlets/ProjectMailingListList)

Oh, one big warning. Rococoa on PPC passes all but one of its tests, but that
shows that it has an 
[issue](https://github.com/umjammer/rococoa/issues)
returning longs from Objective-C methods. Please do
try it on PPC, and 
[let me know](https://rococoa.dev.java.net/servlets/ProjectMailingListList)
any other problems.

 * [Take the Whistlestop Tour](https://github.com/iterate-ch/rococoa/blob/master/Building.md)
 * [How To](https://github.com/iterate-ch/rococoa/blob/wiki/HowTo.md)
 * [Quicktime](https://github.com/iterate-ch/rococoa/blob/wiki/Quicktime.md)
 * [Limitations](https://github.com/iterate-ch/rococoa/blob/wiki/Limitations.md)
 * [Help Wanted](https://github.com/iterate-ch/rococoa/blob/wiki/HelpWanted.md)

---

<sub>image designed by @umjammer, drawn by nano banana</sub>

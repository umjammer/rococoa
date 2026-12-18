/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.cocoa.foundation;

import org.rococoa.Foundation;
import org.rococoa.ObjCClass;
import org.rococoa.ObjCObjectByReference;
import org.rococoa.Rococoa;


/**
 * Compiles and runs AppleScript source, e.g. to have the Finder do what only it can do.
 * <p>
 * Scripting another application needs the user's Automation permission, the first run asks for it.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 */
public abstract class NSAppleScript extends NSObject {

    @SuppressWarnings("hiding")
    private static final _Class CLASS = Rococoa.createClass("NSAppleScript", _Class.class);

    private interface _Class extends ObjCClass {
        NSAppleScript alloc();
    }

    /** error info key, value type {@link NSString} */
    public static final String NSAppleScriptErrorMessage = "NSAppleScriptErrorMessage";
    /** error info key, value type {@link NSNumber} */
    public static final String NSAppleScriptErrorNumber = "NSAppleScriptErrorNumber";
    /** error info key, value type {@link NSString} */
    public static final String NSAppleScriptErrorBriefMessage = "NSAppleScriptErrorBriefMessage";

    /** @param source AppleScript source code */
    public static NSAppleScript scriptWithSource(String source) {
        return CLASS.alloc().initWithSource(source);
    }

    /** Original signature : <code>instancetype initWithSource:(NSString*)</code> */
    public abstract NSAppleScript initWithSource(String source);

    /** Original signature : <code>NSString* source</code> */
    public abstract String source();

    public abstract boolean isCompiled();

    /** Original signature : <code>BOOL compileAndReturnError:(NSDictionary**)</code> */
    public abstract boolean compileAndReturnError(ObjCObjectByReference errorInfo);

    /** Original signature : <code>NSAppleEventDescriptor* executeAndReturnError:(NSDictionary**)</code> */
    public abstract NSAppleEventDescriptor executeAndReturnError(ObjCObjectByReference errorInfo);

    /**
     * Runs this script, on the main thread.
     * <p>
     * The reply of an Apple event sent to another application, e.g. the Finder, never reaches
     * a script run on any other thread of a java process, which then waits forever.
     *
     * @return the result of the script, its {@link NSAppleEventDescriptor#descriptorType()} is
     *         {@link NSAppleEventDescriptor#typeNull} when the script returns nothing
     * @throws ScriptException the script failed to compile or to run
     */
    public NSAppleEventDescriptor execute() {
        ObjCObjectByReference errorInfo = new ObjCObjectByReference();
        NSAppleEventDescriptor result = Foundation.callOnMainThread(() -> executeAndReturnError(errorInfo));
        if (result == null) {
            throw new ScriptException(errorInfo);
        }
        return result;
    }

    /**
     * Quotes a java string as an AppleScript string literal, so that it can be spliced into source.
     */
    public static String quote(String string) {
        return '"' + string.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    /** A script that failed, with the AppleScript error number, e.g. -10000 errAEEventFailed. */
    public static class ScriptException extends IllegalStateException {

        private final int errorNumber;

        ScriptException(ObjCObjectByReference errorInfo) {
            this(errorInfo.getValueAs(NSDictionary.class));
        }

        private ScriptException(NSDictionary info) {
            super(messageOf(info));
            NSObject number = info == null ? null : info.objectForKey(NSAppleScriptErrorNumber);
            this.errorNumber = number == null ? 0 : Rococoa.cast(number, NSNumber.class).intValue();
        }

        /** 0 when the script did not say */
        public int errorNumber() {
            return errorNumber;
        }

        private static String messageOf(NSDictionary info) {
            if (info == null) {
                return "unknown error";
            }
            NSObject message = info.objectForKey(NSAppleScriptErrorMessage);
            NSObject number = info.objectForKey(NSAppleScriptErrorNumber);
            return (message == null ? "unknown error" : message.toString()) + (number == null ? "" : " (" + number + ")");
        }
    }
}

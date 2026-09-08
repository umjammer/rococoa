/*
 * Copyright (c) 2022 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.cocoa.coregraphics;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import javax.imageio.ImageIO;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;

import org.rococoa.cocoa.appkit.NSImage;
import org.rococoa.cocoa.corefoundation.CoreFoundation;
import org.rococoa.cocoa.coreimage.CIImage;
import org.rococoa.cocoa.foundation.NSData;
import org.rococoa.cocoa.vision.VisionLibrary;

import static java.lang.System.getLogger;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGBitmapAlphaInfoMask;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGBitmapByteOrder16Little;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGBitmapByteOrder32Little;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGBitmapByteOrderMask;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGBitmapFloatComponents;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGColorSpaceModelCMYK;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGColorSpaceModelIndexed;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGColorSpaceModelMonochrome;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaFirst;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaNone;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaNoneSkipFirst;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaNoneSkipLast;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaOnly;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaPremultipliedFirst;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.kCGImageAlphaPremultipliedLast;
import static org.rococoa.cocoa.coregraphics.CoreGraphicsLibrary.library;


/**
 * CGImage.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2022-09-11 nsano initial version <br>
 * @see "https://developer.apple.com/documentation/coregraphics/cgimage?language=objc"
 */
public class CGImage {

    private static final Logger logger = getLogger(CGImage.class.getName());

    /** CGImageRef */
    private final Pointer /* CGImageRef */ image;

    /** utility NSImage -> CGImageRef */
    private static Pointer /* CGImageRef */ initFrom(InputStream stream) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int l = 0;
        while (true) {
            int r = stream.read(b, 0, b.length);
            if (r < 0) break;
            baos.write(b, 0, r);
            l += r;
        }
        return initFrom(baos.toByteArray());
    }

    private static Pointer /* CGImageRef */ initFrom(byte[] data) throws IOException {
        NSImage image = NSImage.imageWithData(NSData.dataWithBytes(data));
        return image.CGImageForProposedRect_context_hints(null, null, null);
    }

    /** */
    public CGImage(InputStream stream) throws IOException {
        this.image = initFrom(stream);
    }

    /** */
    public CGImage(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        this.image = initFrom(baos.toByteArray());
    }

    /** */
    public CGImage(Pointer /* CGImageRef */ cgImageRef) {
        this.image = cgImageRef;
        int cBits = CoreGraphicsLibrary.library.CGImageGetBitsPerComponent(image);
        int bits = CoreGraphicsLibrary.library.CGImageGetBitsPerPixel(image);
logger.log(Level.TRACE, String.format("cgImage: %dx%d, cb:%d, b:%d%n", getWidth(), getHeight(), cBits, bits));
    }

    @Override
    public String toString() {
        return "CGImage: " + getWidth() + "x" + getHeight() + ", " + image;
    }

    /** */
    public void dispose() {
        library.CGImageRelease(image);
    }

    /** */
    public int getWidth() {
        return library.CGImageGetWidth(image);
    }

    /** */
    public int getHeight() {
        return library.CGImageGetHeight(image);
    }

    /**
     * Converts this bitmap into a {@link BufferedImage}, laying out the components the way the
     * image's {@code CGBitmapInfo} says they are stored: where the alpha sits, whether the pixel
     * is little endian, and how wide a component is.
     */
    public BufferedImage toBufferedImage() {

        int width = getWidth();
        int height = getHeight();
        int cBits = library.CGImageGetBitsPerComponent(image);
        int bits = library.CGImageGetBitsPerPixel(image);
        int stride = library.CGImageGetBytesPerRow(image);
        Pointer colorSpace = library.CGImageGetColorSpace(image);
        int colorModel = library.CGColorSpaceGetModel(colorSpace);
        int bitmapInfo = library.CGImageGetBitmapInfo(image);
logger.log(Level.DEBUG, String.format("cgImage: %dx%d, cBits:%d, bits:%d, stride:%d, cm:%d, info:0x%x%n", width, height, cBits, bits, stride, colorModel, bitmapInfo));

        if (cBits < 8 || colorModel == kCGColorSpaceModelIndexed || colorModel == kCGColorSpaceModelCMYK) {
            throw new UnsupportedOperationException(String.format("cBits: %d, colorModel: %d", cBits, colorModel));
        }

        int alphaInfo = bitmapInfo & kCGBitmapAlphaInfoMask;
        int byteOrder = bitmapInfo & kCGBitmapByteOrderMask;
        boolean floats = (bitmapInfo & kCGBitmapFloatComponents) != 0;
        boolean little = byteOrder == kCGBitmapByteOrder16Little || byteOrder == kCGBitmapByteOrder32Little;
        int cNum = bits / cBits;
        int cBytes = cBits / 8;

        int[] offsets = componentOffsets(colorModel, alphaInfo, cNum, byteOrder, cBits);
        boolean hasAlpha = offsets[3] >= 0;
        boolean premultiplied = alphaInfo == kCGImageAlphaPremultipliedFirst || alphaInfo == kCGImageAlphaPremultipliedLast;

        Pointer dataProvider = library.CGImageGetDataProvider(image);
        Pointer data = library.CGDataProviderCopyData(dataProvider);
        assert data != null : "image is null";
        Pointer buffer = library.CFDataGetBytePtr(data); // TODO data is null
        byte[] src = buffer.getByteArray(0, stride * height);
        CoreFoundation.library.CFRelease(data);

        BufferedImage bi = new BufferedImage(width, height,
                hasAlpha ?
                        premultiplied ? BufferedImage.TYPE_4BYTE_ABGR_PRE : BufferedImage.TYPE_4BYTE_ABGR :
                        BufferedImage.TYPE_3BYTE_BGR);
        byte[] dst = ((DataBufferByte) bi.getRaster().getDataBuffer()).getData();

        // TYPE_4BYTE_ABGR is stored as A, B, G, R and TYPE_3BYTE_BGR as B, G, R
        int dNum = hasAlpha ? 4 : 3;
        int rP = dNum - 1, gP = dNum - 2, bP = dNum - 3;

        int dP = 0;
        for (int y = 0; y < height; y++) {
            int sP = y * stride;
            for (int x = 0; x < width; x++) {
                dst[dP + rP] = (byte) component(src, sP, offsets[0], cBits, floats, little);
                dst[dP + gP] = (byte) component(src, sP, offsets[1], cBits, floats, little);
                dst[dP + bP] = (byte) component(src, sP, offsets[2], cBits, floats, little);
                if (hasAlpha) {
                    dst[dP] = (byte) component(src, sP, offsets[3], cBits, floats, little);
                }
                dP += dNum;
                sP += cNum * cBytes;
            }
        }

        return bi;
    }

    /**
     * Where the R, G, B and A components sit inside a source pixel, in component units.
     * -1 marks a component the bitmap does not carry.
     */
    private static int[] componentOffsets(int colorModel, int alphaInfo, int cNum, int byteOrder, int cBits) {
        boolean first = alphaInfo == kCGImageAlphaPremultipliedFirst
                || alphaInfo == kCGImageAlphaFirst
                || alphaInfo == kCGImageAlphaNoneSkipFirst;
        boolean opaque = alphaInfo == kCGImageAlphaNone
                || alphaInfo == kCGImageAlphaNoneSkipLast
                || alphaInfo == kCGImageAlphaNoneSkipFirst;
        int colors = alphaInfo == kCGImageAlphaOnly ? 0 : colorModel == kCGColorSpaceModelMonochrome ? 1 : 3;

        int[] offsets = {-1, -1, -1, -1};
        int c = first ? 1 : 0; // the first color component follows a leading alpha
        for (int i = 0; i < 3; i++) {
            if (colors > 0) {
                offsets[i] = c + (colors == 1 ? 0 : i); // a gray value feeds R, G and B alike
            }
        }
        if (!opaque) {
            offsets[3] = first ? 0 : colors;
        }

        // a 32 bit little endian pixel holds its four components back to front
        if (byteOrder == kCGBitmapByteOrder32Little && cBits == 8 && cNum == 4) {
            for (int i = 0; i < offsets.length; i++) {
                if (offsets[i] >= 0) {
                    offsets[i] = cNum - 1 - offsets[i];
                }
            }
        }

        return offsets;
    }

    /** Reads the component at {@code offset} of the pixel at {@code pixel}, scaled to 8 bits. Absent components read as 0. */
    private static int component(byte[] src, int pixel, int offset, int cBits, boolean floats, boolean little) {
        if (offset < 0) {
            return 0;
        }
        int cBytes = cBits / 8;
        int p = pixel + offset * cBytes;
        if (floats) {
            float v = cBits == 16 ?
                    halfToFloat(little ?
                            src[p] & 0xff | (src[p + 1] & 0xff) << 8 :
                            (src[p] & 0xff) << 8 | src[p + 1] & 0xff) :
                    Float.intBitsToFloat(little ?
                            src[p] & 0xff | (src[p + 1] & 0xff) << 8 | (src[p + 2] & 0xff) << 16 | (src[p + 3] & 0xff) << 24 :
                            (src[p] & 0xff) << 24 | (src[p + 1] & 0xff) << 16 | (src[p + 2] & 0xff) << 8 | src[p + 3] & 0xff);
            int i = Math.round(v * 255);
            return i < 0 ? 0 : Math.min(i, 255);
        }
        // a wider component is cut down to its 8 most significant bits
        return src[little ? p + cBytes - 1 : p] & 0xff;
    }

    /** IEEE 754 binary16 -> float, {@code Float.float16ToFloat} is not available on 17. */
    private static float halfToFloat(int h) {
        int s = h & 0x8000;
        int e = (h >> 10) & 0x1f;
        int m = h & 0x3ff;
        if (e == 0) {
            return (s == 0 ? 1 : -1) * m * 0x1p-24f; // zero or subnormal
        }
        if (e == 0x1f) {
            return m == 0 ? s == 0 ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY : Float.NaN;
        }
        return Float.intBitsToFloat(s << 16 | (e - 15 + 127) << 23 | m << 13);
    }

    /** */
    public CIImage toCIImage() {
        return CIImage.imageWithCGImage(image);
    }

    /** */
    public Pointer pointer() {
        return image;
    }

    /**
     * utility
     * @return normalized by VNImagePointForNormalizedPoint
     * @see VisionLibrary#library#VNImagePointForNormalizedPoint
     */
    public Point normalize(CGPoint original) {
        CGPoint cp = (VisionLibrary.library.VNImagePointForNormalizedPoint(
                original, new NativeLong(this.getWidth()), new NativeLong(this.getHeight())));
        return new Point(cp.x.intValue(), this.getHeight() - cp.y.intValue());
    }
}

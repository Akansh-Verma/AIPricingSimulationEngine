package com.pricing.ingestion.service;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

final class StreamUtils {

    private StreamUtils() {
    }

    static InputStream maybeDecompress(InputStream input, String fileName) throws IOException {
        BufferedInputStream buffered = new BufferedInputStream(input);
        buffered.mark(2);
        int b0 = buffered.read();
        int b1 = buffered.read();
        buffered.reset();
        boolean gzipMagic = b0 == 0x1f && b1 == 0x8b;
        boolean gzipExtension = fileName != null && fileName.toLowerCase().endsWith(".gz");
        if (gzipMagic || gzipExtension) {
            return new GZIPInputStream(buffered);
        }
        return buffered;
    }
}

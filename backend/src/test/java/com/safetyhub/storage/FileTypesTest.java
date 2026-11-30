package com.safetyhub.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.safetyhub.exception.ApiException;

class FileTypesTest {
    @Test
    void acceptsPngMagic() {
        byte[] png = java.util.Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");
        assertEquals("image/png", FileTypes.detect("png", png));
    }

    @Test
    void rejectsHtmlDisguisedAsText() {
        assertThrows(ApiException.class, () -> FileTypes.detect("md", "<script>alert(1)</script>".getBytes()));
    }

    @Test
    void rejectsExecutableExtension() {
        assertThrows(ApiException.class, () -> FileTypes.detect("exe", new byte[] {0x4D, 0x5A}));
    }

    @Test
    void stripsPathFromFilename() {
        assertEquals("note.md", FileTypes.safeName("..\\secret\\note.md"));
    }
}

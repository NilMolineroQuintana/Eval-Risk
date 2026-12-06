package nil.eval.risk

import nil.eval.risk.domain.model.LinkCodeFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkCodeFormatTest {

    @Test
    fun `solo son validos los codigos de seis digitos`() {
        assertTrue(LinkCodeFormat.isValid("123456"))
        assertTrue(LinkCodeFormat.isValid("000042"))
        assertFalse(LinkCodeFormat.isValid("12345"))
        assertFalse(LinkCodeFormat.isValid("1234567"))
        assertFalse(LinkCodeFormat.isValid("12a456"))
        assertFalse(LinkCodeFormat.isValid(""))
    }

    @Test
    fun `el payload del QR se puede volver a leer`() {
        val payload = LinkCodeFormat.toQrPayload("004217")
        assertEquals("004217", LinkCodeFormat.parse(payload))
    }

    @Test
    fun `parse acepta el codigo escrito a mano con espacios`() {
        assertEquals("123456", LinkCodeFormat.parse(" 123456 "))
    }

    @Test
    fun `parse rechaza QR ajenos a la app`() {
        assertNull(LinkCodeFormat.parse("https://example.com"))
        assertNull(LinkCodeFormat.parse("evalrisk:link:abc"))
        assertNull(LinkCodeFormat.parse("otraapp:link:123456"))
    }
}

package dev.linkora.community.sample.subdomain

import org.junit.Assert.assertTrue
import org.junit.Test

class SampleSubdomainProtocolTest {
    @Test
    fun `preview returns reserved invalid domain`() {
        val response = SampleSubdomainProtocol.handle(
            "linkora-module/1\naction=hostname.preview\nlabel=My Project",
        )

        assertTrue(response.contains("hostname=my-project.community.invalid"))
        assertTrue(response.contains("reserved=false"))
    }

    @Test
    fun `unknown action fails closed`() {
        val response = SampleSubdomainProtocol.handle("linkora-module/1\naction=shell")

        assertTrue(response.contains("ok=false"))
        assertTrue(response.contains("error=unsupported_action"))
    }
}

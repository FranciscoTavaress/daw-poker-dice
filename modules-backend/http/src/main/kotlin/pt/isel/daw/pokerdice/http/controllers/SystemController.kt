package pt.isel.daw.pokerdice.http.controllers

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import pt.isel.daw.pokerdice.http.controllers.helpers.Uris
import java.net.InetAddress

@RestController
class SystemController {

    @GetMapping("${Uris.SYSTEM}/info")
    fun getSystemInfo(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(
            mapOf(
                "hostname" to InetAddress.getLocalHost().hostName,
                "ip" to InetAddress.getLocalHost().hostAddress
            )
        )
    }
}
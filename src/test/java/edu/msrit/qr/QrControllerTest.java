package edu.msrit.qr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class QrControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private QrService qrService;

    @Test
    void generatesPngImage() throws Exception {
        byte[] body = mvc.perform(get("/qr").param("text", "hello"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn().getResponse().getContentAsByteArray();

        // Every PNG file starts with the bytes 0x89 'P' 'N' 'G'.
        assertThat(body).startsWith(0x89, 'P', 'N', 'G');
    }

    @Test
    void imageHasRequestedSize() throws Exception {
        byte[] body = mvc.perform(get("/qr").param("text", "hello").param("size", "250"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(body));
        assertThat(image.getWidth()).isEqualTo(250);
        assertThat(image.getHeight()).isEqualTo(250);
    }

    @Test
    void decodingGivesBackTheOriginalText() {
        String text = "https://www.msrit.edu/devops?id=1MS24CI014";
        byte[] png = qrService.generate(text, 300);

        assertThat(qrService.decode(new ByteArrayInputStream(png))).isEqualTo(text);
    }

    @Test
    void decodeEndpointReadsUploadedImage() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "qr.png", MediaType.IMAGE_PNG_VALUE, qrService.generate("DevOps CIE", 300));

        mvc.perform(multipart("/qr/decode").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("DevOps CIE"));
    }

    @Test
    void blankTextIsRejected() throws Exception {
        mvc.perform(get("/qr").param("text", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("text is required"));
    }

    @Test
    void sizeOutsideLimitsIsRejected() throws Exception {
        mvc.perform(get("/qr").param("text", "hello").param("size", "5000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nonImageUploadIsRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.txt", MediaType.TEXT_PLAIN_VALUE, "not a picture".getBytes());

        mvc.perform(multipart("/qr/decode").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("the uploaded file is not an image"));
    }

    @Test
    void healthEndpointsAreUp() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health/readiness")).andExpect(jsonPath("$.status").value("UP"));
    }
}

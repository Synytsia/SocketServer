package com.agroprosperis.apphotoclient.api;

import com.agroprosperis.apphotoclient.socket.SocketClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import static com.agroprosperis.apphotoclient.api.utils.HeaderUtil.createJsonHeaders;

@RestController
@RequestMapping("/photos")
public class PhotoResource {

    @GetMapping(path = "", produces = MediaType.IMAGE_JPEG_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> getPhotoById(
            @RequestHeader(value = "ip") String ip,
            @RequestHeader(value = "camera") int camera,
            @RequestHeader(value = "attempts", required = false) int attempts) throws IOException {

        byte[] fileBytes = new SocketClient().getPhoto(ip, camera, attempts);
        if (ObjectUtils.isEmpty(fileBytes)) {
            return new ResponseEntity(createJsonHeaders(), HttpStatus.BAD_REQUEST);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentLength(fileBytes.length);
        return new ResponseEntity(fileBytes, headers, HttpStatus.OK);

    }
}
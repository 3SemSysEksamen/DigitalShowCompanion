package org.example.backend.controller.imageserver;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

@RestController
@RequestMapping(value="/api/images")
public class FileController {
    String lastFoundImageType;

    @GetMapping("/breed/{filename}")
    public ResponseEntity<byte[]> getBreedImage(@PathVariable("filename") String fileName) throws FileNotFoundException{
        byte[] image = readFile("breeds/" + fileName);
        if(lastFoundImageType.equals(".png")){
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(image);
        }
        else{
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image);
        }
    }

    @GetMapping("/dog/{filename}")
    public ResponseEntity<byte[]> getDogImage(@PathVariable("filename") String fileName) throws FileNotFoundException{
        byte[] image = readFile("dogs/" + fileName);
        if(lastFoundImageType.equals(".png")){
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(image);
        }
        else{
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image);
        }
    }


        private byte[] readFile(String fileName) throws ImageNotFoundException {
        final String filePathRoot = "src/main/java/org/example/backend/controller/imageserver/images/";
        byte[] bytes;
        try{
            File path = new File(filePathRoot + fileName + ".jpg");
            bytes = new byte[(int)path.length()];
            FileInputStream fileInputStream = new FileInputStream(path);
            fileInputStream.read(bytes);
            fileInputStream.close();
            lastFoundImageType = ".jpg";

        } catch(FileNotFoundException e){
            try{
                File path = new File(filePathRoot + fileName + ".png");
                bytes = new byte[(int)path.length()];
                FileInputStream fileInputStream = new FileInputStream(path);
                fileInputStream.read(bytes);
                fileInputStream.close();
                lastFoundImageType = ".png";

            }catch(FileNotFoundException a){
                throw new ImageNotFoundException("Image with name " + fileName + " could not be found.");
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return bytes;
    }
}

package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class ImageListTest {

    @Test
    public void testInvalidFilePathValidity1(){
        assertFalse(ImageList.checkFilePath("blabla"));
    }

    @Test
    public void testInvalidFilePathValidity2(){
        assertFalse(ImageList.checkFilePath("/blabla/blabla"));
    }

    @Test
    public void testInvalidFilePathValidity3(){
        assertFalse(ImageList.checkFilePath("src/main/resources/image/bakckground.png"));
    }

    @Test
    public void testInvalidFilePathValidity4(){
        assertFalse(ImageList.checkFilePath("src/main/resources/image/bakck ground.png"));
    }

    @Test
    public void testValidFilePathValidity1(){
        assertTrue(ImageList.checkFilePath("src/main/resources/image/background.png"));
    }
}
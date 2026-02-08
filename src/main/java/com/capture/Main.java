package com.capture;

import nu.pattern.OpenCV;
import org.opencv.core.*;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.objdetect.Objdetect;
import org.opencv.videoio.VideoCapture;

import java.io.*;
import java.nio.file.Files;

public class Main {

    private static String extractResourceToTempFile(String resourceName) throws IOException {
        try (InputStream is = Main.class.getResourceAsStream("/" + resourceName)) {
            if (is == null) throw new FileNotFoundException("Resource not found: " + resourceName);
            File temp = Files.createTempFile("cascade-", ".xml").toFile();
            temp.deleteOnExit();
            try (OutputStream os = new FileOutputStream(temp)) {
                is.transferTo(os);
            }
            return temp.getAbsolutePath();
        }
    }

    public static void main(String[] args) throws Exception {
        // Loads OpenCV natives from the OpenPnP dependency
        OpenCV.loadLocally();

        // Put haarcascade_frontalface_default.xml in: src/main/resources/
        String cascadePath = extractResourceToTempFile("haarcascade_frontalface_default.xml");
        CascadeClassifier faceCascade = new CascadeClassifier(cascadePath);

        if (faceCascade.empty()) {
            System.err.println("Could not load cascade classifier from: " + cascadePath);
            return;
        }

        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            System.err.println("Could not open camera");
            return;
        }

        Mat frame = new Mat();
        Mat gray = new Mat();

        while (true) {
            if (!camera.read(frame) || frame.empty()) {
                System.err.println("Error: Could not read frame.");
                break;
            }

            Imgproc.cvtColor(frame, gray, Imgproc.COLOR_BGR2GRAY);
            Imgproc.equalizeHist(gray, gray);

            MatOfRect faces = new MatOfRect();
            faceCascade.detectMultiScale(
                    gray,
                    faces,
                    1.1,
                    5,
                    Objdetect.CASCADE_SCALE_IMAGE,
                    new Size(60, 60),
                    new Size()
            );

            for (Rect r : faces.toArray()) {
                Imgproc.rectangle(frame, r, new Scalar(0, 255, 0), 2);
            }

            HighGui.imshow("Face Detection", frame);

            if (HighGui.waitKey(1) == 27) break; // ESC
        }

        camera.release();
        HighGui.destroyAllWindows();
    }
}

/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.scenes;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Pair;
import javafx.scene.image.Image;

import java.awt.*;
import java.net.URL;

public class MainCtrl {

    private Stage stage;
    private Scene scene;

    /**
     * this method initializes the stage
     * @param stage this is a stage object
     * @param nodes this is a Notes Controller and Parent pair object
     */
    public void initialize(Stage stage, Pair<NotesCtrl, Parent> nodes) {
        this.stage = stage;
        scene = new Scene(nodes.getValue(), Color.WHITE);

        stage.setMinHeight(500);
        stage.setMinWidth(900);

        String css = this.getClass().getResource("Contrast.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.getIcons().add(new Image("client/scenes/AppLogo.png"));


        /// these lines of code make it so the app icon shows up on Mac
        String nameOfOs = System.getProperty("os.name");
        if (nameOfOs.contains("Mac")) {

            URL url = getClass().getResource("AppLogo.png");
            if (url == null) {
                System.out.println("Resource not found!");
            } else {
                System.out.println("Resource loaded successfully: " + url);
                java.awt.Image dockIcon = Toolkit.getDefaultToolkit().getImage(url);
                Taskbar.getTaskbar().setIconImage(dockIcon);
            }
        }

        stage.setTitle("NetNote");

        this.stage.setScene(scene);
        this.stage.show();

        NotesCtrl notesCtrl = nodes.getKey();
        notesCtrl.setScene(scene);
    }
}
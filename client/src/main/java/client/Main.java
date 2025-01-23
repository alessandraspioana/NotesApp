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
package client;

import static com.google.inject.Guice.createInjector;

import java.io.IOException;
import java.net.URISyntaxException;

import client.scenes.MainCtrl;
import client.scenes.NotesCtrl;
import client.utils.SynchronizationControl;
import com.google.inject.Injector;

import javafx.application.Application;
import javafx.stage.Stage;

import client.utils.ServerUtils;

public class Main extends Application {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    /**
     * this method just starts upp the app in a try-catch block
     * @param args command-line arguments
     * @throws URISyntaxException if there is an error with URI syntax during application startup.
     * @throws IOException if an I/O error occurs during application startup.
     */
    public static void main(String[] args) throws URISyntaxException, IOException {
        try {
            launch();
        }
        catch(Exception error){
                error.printStackTrace();
        }
        finally{
            System.exit(0);
        }
    }

    /**
     * this starts up the stage (JavaFX application)
     * This method is called when the application is launched. It loads the FXML for the notes scene,
     * initializes the {@link MainCtrl} controller, and sets up the primary stage with the loaded scene.
     *
     * @param primaryStage this is a stage that we input
     * @throws Exception idk
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        var serverUtils = INJECTOR.getInstance(ServerUtils.class);

        ///this pops up an error message if the server is not started when the client is trying to be run
        if(!serverUtils.isServerAvailable()) {
            var msg = "Server needs to be started before the client, but it does not seem to be available. Shutting down.";
            System.err.println(msg);
            return;
        }

        var nodes = FXML.load(NotesCtrl.class, "client", "scenes", "Notes.fxml");
        var synchronization = INJECTOR.getInstance(SynchronizationControl.class);

        synchronization.initialize(nodes.getKey());

        var mainCtrl = INJECTOR.getInstance(MainCtrl.class);
        mainCtrl.initialize(primaryStage, nodes);





    }
}
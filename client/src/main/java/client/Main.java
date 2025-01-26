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
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.util.prefs.Preferences;

import client.scenes.MainCtrl;
import client.scenes.NotesCtrl;
import client.services.NoteService;
import client.utils.SynchronizationControl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Injector;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import client.utils.ServerUtils;
import org.glassfish.jersey.client.ClientConfig;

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

    public boolean isServerAvailable() {
        try {
            NoteService ns = new NoteService(HttpClient.newHttpClient(), new ObjectMapper());
            ns.getAllNotes();
        } catch (Exception e) {
            return false;
        }
        return true;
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
        if(!isServerAvailable()) {
            Preferences prefs = Preferences.userNodeForPackage(NotesCtrl.class);
            String serv = "http"+prefs.get("server", "://localhost:8080/");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error connecting to server");
            alert.setContentText("No netnote server available under "+serv);
            alert.showAndWait();
            return;
        }

        var nodes = FXML.load(NotesCtrl.class, "client", "scenes", "Notes.fxml");
        var synchronization = INJECTOR.getInstance(SynchronizationControl.class);

        synchronization.initialize(nodes.getKey());

        var mainCtrl = INJECTOR.getInstance(MainCtrl.class);
        mainCtrl.initialize(primaryStage, nodes);





    }
}
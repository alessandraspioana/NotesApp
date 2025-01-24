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

import client.scenes.NotesCtrl;
import client.services.MarkdownService;
import client.utils.SynchronizationControl;
import com.google.inject.Binder;
import com.google.inject.Module;
import com.google.inject.Provides;
import com.google.inject.Scopes;

import client.scenes.MainCtrl;

import java.net.http.HttpClient;

public class MyModule implements Module {

    /**
     *Configures dependency injection bindings for the application.
     *Binds the following components as singletons:
     *MainCtrl - Main application controller.
     *MarkdownService - Service for rendering Markdown.
     *
     *@param binder the {@link Binder} to configure bindings.
     */
    @Override
    public void configure(Binder binder) {
        binder.bind(MainCtrl.class).in(Scopes.SINGLETON);
        binder.bind(MarkdownService.class).in(Scopes.SINGLETON); // Register MarkdownService
        binder.bind(SynchronizationControl.class).in(Scopes.SINGLETON);
        binder.bind(NotesCtrl.class).in(Scopes.SINGLETON);
    }

    @Provides
    HttpClient getClient() {
        return HttpClient.newHttpClient();
    }



}
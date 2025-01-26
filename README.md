# CSEP Team 16

<!-- TOC -->
* [CSEP Team 16](#csep-team-16)
    * [Installation and Run](#installation-and-run)
        * [Clone the Repository](#clone-the-repository)
        * [Run the project](#run-the-project)
  * [Overview](#overview)
  * [Functionalities](#functionalities)
      * [4.1 Basic Requirements](#41-basic-requirements)
  * [Additional functionalities](#additional-functionalities)
      * [4.2 Multi Collections](#42-multi-collections)
      * [4.3 Embedded Files](#43-embedded-files)
      * [4.4 Interconnected content](#44-interconnected-content)
      * [4.5 Automated Change Syncronization](#45-automated-change-syncronization)
      * [4.6 Live Language Selection](#46-live-language-selection)
  * [Meaningful extensions](#meaningful-extensions)
      * [4.2 Multi Collections](#42-multi-collections-1)
      * [4.3 Embedded Files](#43-embedded-files-1)
      * [4.4 Interconnected content](#44-interconnected-content-1)
      * [4.5 Automated Change Syncronization](#45-automated-change-syncronization-1)
      * [4.6 Live Language Selection](#46-live-language-selection-1)
  * [Architecture (to be reviewed)](#architecture-to-be-reviewed)
  * [API Documentation (to be filled in)](#api-documentation-to-be-filled-in)
  * [Prerequisites (to be filled in)](#prerequisites-to-be-filled-in)
  * [Technology Stack](#technology-stack)
  * [Key Dependencies](#key-dependencies)
<!-- TOC -->


## Installation and Run

### Clone the Repository

Clone with SSH

    git@gitlab.ewi.tudelft.nl:cse1105/2024-2025/teams/csep-team-16.git

Clone with HTTPS

    https://gitlab.ewi.tudelft.nl/cse1105/2024-2025/teams/csep-team-16.git



### Run the project
To run the template project from the command line, you either need to have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven wrapper (`mvnw`). You can then execute

	mvn clean install

to package and install the artifacts for the three subprojects. Afterwards, you can run ...

	cd server
	mvn spring-boot:run

to start the server.
Please note that the server needs to be running, before you can start the client.

To run the client, assuming that you have [Maven](https://maven.apache.org/install.html) installed, you can run the project out-of-the-box from your terminal via

	cd client
	mvn javafx:run

If you receive errors about the `commons` artifact not being available, make sure to run `mvn clean install` before.

Running the template project from within your IDE (Eclipse/IntelliJ) requires setting up OpenJFX.

First download (and unzip!) an [OpenJX SDK](https://openjfx.io).
Make sure that the download *matches your Java JDK version*.
F
Then create a *run configuration* and add the following *VM* commands:

	--module-path="/path/to/javafx-sdk/lib"
	--add-modules=javafx.controls,javafx.fxml,javafx.web

Adjust the module path to *your* local download location and make sure you adapt the path
to the `lib`(!) directory (not just the directory that you unzipped)...

*Tip:* Windows uses `\` to separate path elements.

*Tip:* Make sure not to forget the `/lib` at the end of the path

*Tip:* Double-check that the path is correct. If you receive abstract error messages, like `Module javafx.web not found`
or a segmentation fault, you are likely not pointing to the right folder

## Overview

NetNote Overview
NetNote is a distributed, client-server note-taking application enabling 
users to organize, sync, and manage their notes across multiple devices. 
Users can host notes on decentralized servers, organize them in collections,
write and render Markdown with real-time updates, and embed media.
Features include note filtering via tags, internal linking,
automated change synchronization using WebSockets, multi-language support,
and user-friendly collection management. 

## Functionalities
###  4.1 Basic Requirements
####  1.1 **Create/Update/Delete Notes**
To create a new note, click the `Add` button on the left panel.
Choose a title, then press the `Create` button. 
All available notes will be displayed on the left panel. 

To rename an existing note, `right-click` on the selected note,
choose a new name OR change the title in the title field,
and press `Enter`.
   <p></p>
  To modify the content of a note, click on the note you wish to edit 
and begin typing.The content will be saved automatically on the server.
Changes are shown in real time with Markdown rendering.
   <p></p>

To delete  a note, select it from the list and click the `Delete` button.
   
<p></p>

####  2. **Search Notes**
Search functionality uses keywords and filters the notes with matching 
titles or content.
   
<p></p>

#### 3. **Change theme** 
   To improve user experience, the application allows to change the theme for a better readability.
   <p></p>     

#### 4. **Shortcuts**

- To set the focus to the searchbar / close any popup: `ESC`
- To create new note: `Ctrl + N`
- To cycle through available collection: `Ctrl + LEFT/RIGHT arrow`
- To go to next/previous note: `Ctrl + UP / DOWN`
- To refresh: `Ctrl + H`
- To add media: `Ctrl + F`
- To delete notes: the user should first navigate to noteList by `UP / DOWN arrows` , press `DOWN arrow`, following another `DOWN arrow` then press `ENTER`.

- To navigate without a mouse: use `UP arrow` or `DOWN arrow` to navigate to any part:
  - Navigation in order:
  searchBar->languageButton->collectionsComboBox
  ->tagFilterMenu->clearTagsButton->addMedia
  ->themeButton->undoButton->notesList->newNote
  ->deleteNote->titleField->changeCollectionCombobox->contentArea


- Searching for a term, opening the second hit, adding text to the note, ending the edit with a new search:
  - Press `ESC` to set the focus to the searchbar
  - Type in the searchbar, then press `ENTER` to search
  - Press `ENTER` to open the note and start to edit in the textArea
  - Press `ESC` to end the edit and start a new search


- Creating a new note, adding a Markdown description and seeing the rendered version: Use `Ctrl + N`


- Adding a new note Collection:
1. Press `Ctrl + L` to open collectionsComboBox
2. Use `DOWN arrow` to navigate to Edit collection
3. `ENTER` Edit Collection
4. Type title of collection in title field
5. Press `ENTER` to save.

Note: when the focus is in the ContentArea, keyboard navigation is disabled for the sake of editing. If user wants to navigate to other sites, press `ESC` to set the focus to the searchbar and then keyboard navigation is enabled.

## Additional functionalities
NetNote presents the following additional functionalities:

- 4.2 : Multi-Collections
- 4.3 : Embedded files
- 4.4 : Interconnected content
- 4.5 : Automated Change-Syncronization
- 4.6 : Live Language Switch

#### 4.2 Multi Collections
##### This section discusses the use of "Collections" for organizing and grouping notes.

- In the upper right corner of the app, there is a `Collections` combobox. Clicking the arrow allows users to view all created collections.

  - Choosing a specific collection will filter the notes associated with that collection.
  - Selecting "All" will display all the notes that the user has access to.
  - If the user creates a note while a specific collection is selected, that note will belong to that collection.
  - To change a note's collection, the user can select a collection from the combobox located near the title field of the note.


- To create, delete, or modify a collection, users can click on `Edit Collections`.

    <p></p> 


- Once pressed, the user now has a few options:
  - make a new collection (types in a new title in the title field then presses the `+` button on the left)
  - delete a collection (selects a collection and presses `-` on the left side)
  - edit a collection's name (selects the collection, types in the new title and then presses `Save`)
  - make a collection default * (selects a collection and presses `Make default`)
  * at all times there is a single default collection and notes are stored in that collection if they are not added to a specific collection
  <p> </p>
#### 4.3 Embedded Files
- this section refers to the use of "Embedded Files" inside a note
- the user can add files from their computer into the content of the note
- they can do this by pressing the paperclip (Add Media) button placed next beneath the search bar and to the right of the Clear Tags button

<p>
      <img alt="node" height="100" src="/csep_pictures/add_media.png" width="800">
   </p>

- when pressing this button, the user is prompted with the file explorer from where they can add their desired file
- since only png, jpg, jpeg and mp3 files are allowed, all of the other types of files are "greyed out" and cannot be added
- after a file is added it's name will show up in the media box at the bottom of the screen

<p>
      <img alt="node" height="300" src="/csep_pictures/added_files.png" width="500">
   </p>

- upon addition, the following syntax is added to the content area ![file name](URI that points to the file in the database) - this will be referred to as 'long syntax' from now on
- For mp3 files, the '!' shouldn't be added, and this will create a link to the right, which, when pressed will play the mp3 file (the player is not the best, but this is what flexmark offers)

<p>
      <img alt="node" height="300" src="/csep_pictures/long_syntax.png" width="500">
   </p>

- this syntax allows the file to be rendered by the markdown on the right
- the user also has the option to use the shortened syntax which is ![file name][file name] (this doesn't work for mp3's however) - this will be referred to as 'short syntax' from now on

<p>
      <img alt="node" height="300" src="/csep_pictures/short_syntax.png" width="500">
   </p>

- when the user right-clicks on any file from the aforementioned mediabox, they are prompted with a few options: Add Link, Rename, Delete, Download, Properties

<p>
      <img alt="node" height="200" src="/csep_pictures/file_options.png" width="300">
   </p>

- the 'Add Link' options simply adds the long syntax mentioned above of the selected file wherever the cursor is currently placed (going on the next row if the cursor is currently not on an empty row), thus rendering the file on the right
- the 'Rename' option prompts the user with a pop up in which they can rename the chosen file with a few exceptions: if they try to enter either an empty name, the same name or the name of another file that is in the same note, they will get a red prompt telling them that this is not allowed
- this option also updates all of the long syntax links with the new file name, thus making them still render after renaming (this doesn't apply for short syntax however)
- the 'Delete' option simply deletes the file from the note as well as all mentions of the long syntax (again, this doesn't work for short syntax)
- for performance reasons the markdown preview caches all images for 15 seconds, this allows it not to reload every image on every character typed to avoid flickering with bigger images. This however also means the image's old link might continue to work for a few seconds after a file is deleted/renamed
- the 'Download' allows the user to download the file and use it locally, since the file are stored on the server
- upon click, the user is prompted with the file explorer to choose their desired saving location as well as file name


#### 4.4 Interconnected content
- this section refers to the use of "Tags" inside a note
- a tag is a word preceded by "#" and it is used, alongside collections, to group notes that adress similar subjects
- once a tag is added to a note, it is automatically and dinamically added to the Tags' Menu, located in the upper-left part of the app's interface, under the name of "Filter by Tags"
- the user is able to select multiple tags at the same time to filter notes
- on the right side of the Tags' Menu, there is the "Clear Tags" button which, as expected, removes all the selected tags and the user is now able to see all notes
- clearing all tags can also be done manually by deselecting all selected tags
- in case the user is interested solely about a specific collection, filtering based on tags works only within the desired collection


<p></p>

#### 4.5 Automated Change Synchronization
- Added message handling for different note operations (create/update/delete/sync)
- Implemented real-time updates using WebSocket messages
- Added support for different message types

#### 4.6 Live Language Selection
- NetNote supports 4 languages: English, German, Polish and Dutch
- the Language button is situated in the upper central part of the app's interface
- the button is not called explicitly "Language", instead it shows at all times the appropriate flag for the selected language
- the contents and the name of notes are not translated, but the general interface is (e.g. "Search" and "Show errors" buttons and default text)
- language can be switched at any point while using the app

  <p>
  </p>
  
## Meaningful extensions

The following sections detail what we implemented as part of the meaningful additions.

#### 4.2 Multi Collections
- Drag and drop functionality for rearranging collections in the collection list
- Informational pop-ups that notify the user if any conditions are not respected(title duplication, deleting the default collection, trying to delete a collection that contains notes, server availability).

#### 4.3 Embedded Files

- apart from the quality of life features implemented with the goal of making the embedded files feature as natural and easy-to-use as possible, we have added the abilty to view the metadata of a file by choosing the 'Properties' option
- the 'Properties' option shows a pop up with some of the metadata of the chosen file including: file name, date of adding, file type and file size


<p>
      <img alt="node" height="200" src="/csep_pictures/file_properties.png" width="400">
   </p>
   

#### 4.4 Interconnected content
- the user can individually deselect unwanted tags instead of clearing them all at the same time

#### 4.5 Automated Change Syncronization

#### 4.6 Live Language Selection


## Architecture 
- Spring Boot to build the backend application
- Java FX to build the graphical user interfaces
- Client/Server communication is performed via HTTP and JSON through REST or websockets.
- Client/Server have shared data structures and use Jackson for automated object-mapping to/from JSON.
- It allows concurrent connection to server for at least 10 clients

## Using non default URL in client
- the url is loaded with java's preferences API (https://docs.oracle.com/javase/8/docs/api/java/util/prefs/Preferences.html), if a key with the name of "server" exists it uses it's value for the URLs, otherwise `127.0.0.1:8080` will be used
- the server address format is `://<ip>:<port>/` where the slashes and colon are just characters and `<ip>` and `<port>` are the ip and port accordingly
- for more info on the file location look at https://docs.oracle.com/en/java/javase/11/core/preferences-api1.html, the used file is under `<base-preferences-dir>/client/scenes/prefs.xml`

## Technology Stack

- Java 23
- JavaFX
- Jersey REST Client
- WebSocket Support
- Dependency Injection

## Key Dependencies

- Markdown Processing: FlexMark, CommonMark
- HTTP Client: Apache HttpComponents
- JSON Processing: Jackson
- Testing: JUnit, Mockito
- WebSocket: Java-WebSocket, Apache Tomcat


## Use of generative AI

- ChatGpt was used to create functions for the drag and drop functionality in the lists of notes and collections.
- Tags were added to the "Select tags" menu and the user was able to select more tags at the same time. Thus the actual filtering of the  notes based on these tags was not working properly, since the list of appropriate tags was always empty. Generative AI was used to update the list of filtered notes (onTagSelected and populateMenu) and add a method in the TagService so that the selected tags were actually used to filter the notes.
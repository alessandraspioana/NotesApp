# CSEP Team 16

<!-- TOC -->
* [CSEP Team 16](#csep-team-16)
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
  * [Technology Stack](#technology-stack)
  * [Key Dependencies](#key-dependencies)
  * [Installation and Run](#installation-and-run)
    * [Clone the Repository](#clone-the-repository)
    * [Run the project](#run-the-project)
<!-- TOC -->

## Overview

NetNote is a distributed note-taking application enabling collaborative, real-time note creation and sharing across multiple client instances through a centralized server architecture.
It also allows tags creation for an easier search of interesting notes, file attachments to enhance the content of notes.

## Functionalities
####  4.1 Basic Requirements
  1. **Create/Update/Delete Notes**
     To create a new note click the button "Add" on left panel. Choose the title and press the button "Create". All available notes will be visible on the left panel. To rename and existing note, right click on the selected note and choose another name.
   <p>
      <img alt="node" height="300" src="/csep_pictures/create_note.png" width="300">
      <img alt="node" height="300" src="/csep_pictures/2_create_note.png" width="300">      
   </p>
   To update the content of a note, just click on the note you want to edit it and change the content of it the panel "Content" using Markdown formatting. The content will be saved on the server automatically. The changes are reflected in real time. 
   <p>
      <img alt="node" height="300" src="/csep_pictures/update_note.png" width="300">  
      <img alt="node" height="300" src="/csep_pictures/update_note_2.png" width="300">  
   </p> 
    To delete a note, select the note and click on "Delete" button.
   <p>
      <img alt="node" height="300" src="/csep_pictures/delete_note.png" width="300"> 
   </p>

   2. **Search Notes**
      Search functionality uses keywords and filters only the notes with matching titles or content.
   <p>
      <img alt="node" height="300" src="/csep_pictures/search_title_content.png" width="300">  
   </p>

   3. **Change theme** 
      To improve user experience, the application allows to change the theme for a better readability.
   <p>
      <img alt="node" height="300" src="/csep_pictures/switch_theme.png" width="300">
   </p>  

   4. **Shortcuts**
   
      To ease scrolling around, the app can be used using a set of shortcuts:
      - press ESC to set the focus to the searchbar
      - create new note: Ctrl + N
      - add media: Ctrl + F
      - for delete notes, navigate to noteslist and tab, tab ,then enter deletebutton
      - cycle through available collection: Ctrl + LEFT or RIGHT
      - go to next/previous note: Ctrl + UP / DOWN 
      - Searching for a term, opening the second hit, adding text to the note, ending the edit with a new search: ESC -> TYPE -> ENTER -> ESC
      - Creating a new note, adding a Markdown description and seeing the rendered version: Ctrl + N
      - Adding a new note Collection: Ctrl + L -> Click edit collection -> type title -> ENTER 
      - close any popup: ESC

## Additional functionalities
NetNote presents the following additional functionalities:

- 4.2 : Multi-Collections
- 4.3 : Embedded files
- 4.4 : Interconnected content
- 4.5 : Automated Change-Syncronization
- 4.6 : Live Language Switch

#### 4.2 Multi Collections
- this section refers to the use of "Collections" to arrange and group notes based on their content
- on the upper right side of the app there is the Collections Button. Pressing the arrow allows the user to see all the created collections
- to create/delete/modify a collection, the user presses on "Edit collections".
   <p>
      <img alt="node" height="200" src="/csep_pictures/collections_button.png" width="300">  
      <img alt="node" height="300" src="/csep_pictures/edit_button.png" width="300">  
   </p> 

- Once pressed, the user now has a few options:
  - make a new collection (types in a new title in the title field then presses the "+" button on the left)
  - delete a collection (selects a collection and presses "-" on the left side)
  - edit a collection's name (selects the collection, types in the new title and then presses "Save")
  - make a collection default * (selects a collection and presses "Make default")
  * at all times there is a single default collection and notes are stored in that collection if they are not added to a specific collection
  <p>
      <img alt="node" height="245" src="/csep_pictures/edit_popup.png" width="300">
   </p>
#### 4.3 Embedded Files
- the user can add files from his computer into the content of the note
- they can do this by pressing the paperclip button
<p>
      <img alt="node" height="100" src="/csep_pictures/add_file_button.png" width="400">
   </p>

#### 4.4 Interconnected content
- this section refers to the use of "Tags" inside a note
- a tag is a word preceded by "#" and it is used, alongside collections, to group notes that adress similar subjects
- once a tag is added to a note, it is automatically and dinamically added to the Tags' Menu, located in the upper-left part of the app's interface, under the name of "Filter by Tags"
- the user is able to select multiple tags at the same time to filter notes
- on the right side of the Tags' Menu, there is the "Clear Tags" button which, as expected, removes all the selected tags and the user is now able to see all notes
- clearing all tags can also be done manually by deselecting all selected tags
- in case the user is interested solely about a specific collection, filtering based on tags works only within the desired collection
**Important mention** : AI was used to complete this functionality. It was used for the filtering (updating and/or removing notes) part of this functionality.

<img alt="node" height="100" src="/csep_pictures/tag_buttons.png" width="300"> 
<br>
<img alt="node" height="200" src="/csep_pictures/filter_tags1.png" width="300"> 
<img alt="node" height="200" src="/csep_pictures/filtered_notes.png" width="340">

#### 4.5 Automated Change Syncronization
- Added message handling for different note operations (create/update/delete/sync)
- Implemented real-time updates using WebSocket messages
- Added support for different message types

#### 4.6 Live Language Selection
- NetNote supports 4 languages: English, German, Polish and Dutch
- the Language button is situated in the upper cetral part of the app's interface
- the button is not called explicitely "Language", instead it shows at all times the appropriate flag for the selected language
- the contents and the name of notes are not translated, but the general interface is (e.g. "Search" and "Show errors" buttons and default text)
- language can be switched at any point while using the app

  <p>
      <img alt="node" height="100" src="/csep_pictures/dutch_language.png" width="300">
      <img alt="node" height="100" src="/csep_pictures/polish_language.png" width="300">      
   </p>
## Meaningful extensions

The following sections detail what we implemented as part of the meaningful additions for the 3 extensions we worked on

#### 4.2 Multi Collections

#### 4.3 Embedded Files
- the user can download the added files from a note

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

## API Documentation (to be filled in)
- Endpoint descriptions
- Request/response formats
- Authentication mechanisms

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


## Installation and Run

### Clone the Repository
TO add the command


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
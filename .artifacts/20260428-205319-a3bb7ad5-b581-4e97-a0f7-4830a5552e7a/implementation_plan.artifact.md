# Implementation Plan: Migrating from Deprecated Realm MongoDB to Atlas Data API

Since MongoDB has deprecated Atlas App Services (including the Realm MongoDB SDK), this plan migrates the application to use the **Atlas Data API**. This allows the Android app to perform CRUD operations on MongoDB Atlas via standard HTTPS requests using **Retrofit**, which is more secure and future-proof than using the deprecated SDK or a direct driver connection.

## User Review Required

> [!IMPORTANT]
> **API Key Security**: The Atlas Data API requires an API Key. While I will store it in a dedicated configuration file, please be aware that for production apps, these keys should ideally be retrieved from a secure backend or obfuscated.
> **Deployment**: You must enable the **Data API** in your MongoDB Atlas dashboard for this code to work.

## Proposed Changes

### [Dependencies]
Add Retrofit and Gson for API communication.

#### [app/build.gradle](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/build.gradle)
- Add `retrofit`, `converter-gson`, and `okhttp` logging interceptor.
- Keep `realm-android` for local database needs if any, but we will stop using `io.realm.mongodb`.

---

### [Networking Layer]
Create a clean interface for MongoDB Atlas communication.

#### [NEW] [AtlasDataApi.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/api/AtlasDataApi.java)
- Define Retrofit interface with endpoints for `findOne`, `insertOne`, etc.

#### [NEW] [AtlasClient.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/api/AtlasClient.java)
- Singleton to initialize Retrofit with the base URL and interceptors for the API Key.

#### [NEW] [AtlasConfig.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/api/model/AtlasConfig.java)
- Constants for the App ID, API Key, Cluster Name, Database, and Collection.

---

### [Data Models]
Create request/response models for the Data API.

#### [NEW] [DataApiRequest.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/api/model/DataApiRequest.java)
- Wrappers for MongoDB queries (filter, projection, etc.).

#### [NEW] [UserDoc.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/api/model/UserDoc.java)
- POJO representing the user document in MongoDB.

---

### [UI Refactoring]
Replace deprecated Realm calls with Atlas Data API calls.

#### [LoginActivity.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/ui/account/LoginActivity.java)
- Replace `app.loginAsync` with a Retrofit call to find/verify the user in Atlas.
- Handle registration by inserting a new document into the `users` collection.

#### [AppActivity.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/ui/AppActivity.java)
- Update the login check to use local `PreferenceUtil` (set after successful API login) instead of `app.currentUser()`.

#### [SettingTabFragment.java](file:///C:/Users/siddh/OneDrive/Desktop/MusicPlayer-master/MusicPlayer-master/app/src/main/java/com/ldt/musicr/ui/maintab/setting/SettingTabFragment.java)
- Update the logout logic to clear local session data.

## Verification Plan

### Manual Verification
1.  **Enable Data API**: Verify that the Data API is enabled in Atlas and a valid API Key is generated.
2.  **Test Login**:
    - Enter valid credentials (stored in Atlas) -> Should navigate to `AppActivity`.
    - Enter invalid credentials -> Should show an error message.
3.  **Test Registration**:
    - Register a new user -> Verify the document appears in the Atlas collection.
4.  **Test Persistence**:
    - Log in, close the app, and reopen -> Should skip `LoginActivity`.
    - Log out -> Should return to `LoginActivity`.

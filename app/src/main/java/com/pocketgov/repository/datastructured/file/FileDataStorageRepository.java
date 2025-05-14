package com.pocketgov.repository.datastructured.file;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.pocketgov.repository.FileType;
import com.pocketgov.repository.datastructured.common.DataStorageRepository;
import com.pocketgov.repository.datastructured.util.InstantTransform;
import com.pocketgov.repository.datastructured.util.UUIDTransform;
import com.pocketgov.repository.objectstorage.common.ObjectFileInfo;
import com.pocketgov.repository.objectstorage.common.ObjectStorageException;
import com.pocketgov.repository.objectstorage.common.ObjectStorageRepository;
import com.pocketgov.repository.objectstorage.local.LocalStorageConfig;
import com.pocketgov.repository.objectstorage.local.LocalStorageRepository;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.repository.objectstorage.minio.MinioStorageRepository;

// Simple XML imports
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;
import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.convert.RegistryStrategy;
import org.simpleframework.xml.core.Persister;
import org.simpleframework.xml.strategy.Strategy;
import org.simpleframework.xml.strategy.TreeStrategy;
import org.simpleframework.xml.strategy.Value;
import org.simpleframework.xml.stream.InputNode;
import org.simpleframework.xml.stream.OutputNode;
import org.simpleframework.xml.transform.Matcher;
import org.simpleframework.xml.transform.Transform;
import org.simpleframework.xml.transform.RegistryMatcher;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pocketgov.repository.datastructured.util.UserIdentityTransform;
import com.pocketgov.authentication.model.UserIdentity;

/**
 * File storage implementation, supporting JSON and XML formats
 * This class provides methods to store and retrieve structured data 
 * in file format.
 *
 * @author Zerun Li @u8014096
 */
public class FileDataStorageRepository implements DataStorageRepository {
    private static final String TAG = "FileDataStorageRepo";

    // Constants to control which object storage repository to use (true: MinIO, false: Local)
    private static final boolean USE_MINIO_STORAGE = true;

    private final Context context;
    private final Gson gson;
    private final Serializer xmlSerializer; // Simple XML Serializer
    private final ObjectStorageRepository objectStorage;
    
    /**
     * XML wrapper for ArrayList to solve SimpleXML's inability to directly serialize ArrayLists
     * 
     * @param <T> Type of list elements
     * @author Zerun Li @u8014096
     */
    @Root(name = "list")
    public static class ArrayListWrapper<T> {
        @ElementList(inline = true, entry = "item", required = false)
        private ArrayList<T> items;  // Not using final to allow SimpleXML to modify it

        /**
         * Default constructor required by SimpleXML
         */
        public ArrayListWrapper() {
            this.items = new ArrayList<>();
        }

        /**
         * Constructor with items
         * 
         * @param items The ArrayList to wrap
         */
        public ArrayListWrapper(ArrayList<T> items) {
            this.items = items != null ? items : new ArrayList<>();
        }

        /**
         * Get the wrapped items
         * 
         * @return The ArrayList of items
         */
        public ArrayList<T> getItems() {
            return items;
        }
        
        /**
         * Set the items in the wrapper
         * 
         * @param items The ArrayList to set
         */
        public void setItems(ArrayList<T> items) {
            this.items = items != null ? items : new ArrayList<>();
        }
    }

    /**
     * Typed list wrapper for elements that need special handling
     * 
     * @param <T> Element type
     * @author Zerun Li @u8014096
     */
    @Root(name = "list")
    public static class TypedListWrapper<T> {
        private final Class<T> type;
        
        @ElementList(inline = true, entry = "item", required = false)
        private ArrayList<T> items;
        
        /**
         * Constructor with type
         * 
         * @param type The class type of elements
         */
        public TypedListWrapper(Class<T> type) {
            this.type = type;
            this.items = new ArrayList<>();
        }
        
        /**
         * Constructor with type and items
         * 
         * @param type The class type of elements
         * @param items The ArrayList to wrap
         */
        public TypedListWrapper(Class<T> type, ArrayList<T> items) {
            this.type = type;
            this.items = items != null ? items : new ArrayList<>();
        }
        
        /**
         * Get the wrapped items
         * 
         * @return The ArrayList of items
         */
        public ArrayList<T> getItems() {
            return items;
        }
        
        /**
         * Set the items in the wrapper
         * 
         * @param items The ArrayList to set
         */
        public void setItems(ArrayList<T> items) {
            this.items = items != null ? items : new ArrayList<>();
        }
        
        /**
         * Get the element type
         * 
         * @return The class type of elements
         */
        public Class<T> getType() {
            return type;
        }
    }

    /**
     * XML preprocessor for handling issues before deserialization
     * 
     * @author Zerun Li @u8014096
     */
    private static class XmlPreprocessor {
        /**
         * Attempts to identify and fix issues in XML content
         * 
         * @param xmlContent The XML content to process
         * @return Fixed XML content
         */
        public static String preprocess(String xmlContent) {
            // If Credential related tags are detected but no proper root element, try to add one
            if (xmlContent.contains("<Credential>") && !xmlContent.contains("<Root>")) {
                return wrapWithRoot(xmlContent);
            }
            return xmlContent;
        }
        
        /**
         * Wraps XML content with Root tags
         * 
         * @param xmlContent The XML content to wrap
         * @return Wrapped XML content
         */
        private static String wrapWithRoot(String xmlContent) {
            return "<Root>" + xmlContent + "</Root>";
        }
    }

    /**
     * Special handler for User and Credential type deserialization
     * 
     * @param <T> The type to deserialize to
     * @param xmlBytes The XML bytes to deserialize
     * @param type The target type
     * @return Deserialized object or null if special handling fails
     * @author Zerun Li @u8014096
     */
    @SuppressWarnings("unchecked")
    private <T> T deserializeSpecialTypes(byte[] xmlBytes, java.lang.reflect.Type type) {
        try {
            // Convert XML to text
            String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
            
            // Preprocess XML content
            xmlContent = XmlPreprocessor.preprocess(xmlContent);
            
            // Check if it's a list of special types
            if (type instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) type;
                java.lang.reflect.Type rawType = paramType.getRawType();
                
                // If it's a List or ArrayList, get the element type
                if ((rawType.equals(List.class) || rawType.equals(ArrayList.class)) 
                        && paramType.getActualTypeArguments().length > 0) {
                    java.lang.reflect.Type elemType = paramType.getActualTypeArguments()[0];
                    String typeName = elemType.toString();
                    
                    // Check element type
                    if (typeName.contains("Credential")) {
                        // Try to handle using JSON conversion
                        try {
                            Log.d(TAG, "Attempting to process Credential list using JSON");
                            return safeFromJson(xmlContent, type);
                        } catch (Exception e) {
                            Log.w(TAG, "JSON processing of Credential list failed: " + e.getMessage());
                        }
                    }
                }
            }
            
            // Return null by default, indicating unable to process with special handling
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Special type deserialization failed: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Constructor for FileDataStorageRepository
     * Initializes GSON and XML serializers and configures the object storage
     * 
     * @throws IllegalStateException if storage configurations are not initialized
     * @author Zerun Li @u8014096
     */
    public FileDataStorageRepository() {
        try {
            // Check if file storage config is initialized
            FileStorageConfig.getDataDirectory();
            // Ensure local storage config is initialized (required for LocalStorageRepository)
            LocalStorageConfig.getBaseDirectory();
            // If using MinIO, ensure MinIO config is initialized
            if (USE_MINIO_STORAGE) {
                MinioConfig.getEndpoint(); // Call a method that requires initialization to trigger check
            }
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Storage configurations (FileStorageConfig, LocalStorageConfig, MinioConfig) must be initialized before using FileDataStorageRepository", e);
        }

        // Initialize GSON serialization tool
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, new InstantTypeAdapter()) // JSON adapter
                .registerTypeAdapter(UUID.class, new UUIDTypeAdapter())
                .setPrettyPrinting()
                .create();

        try {
            // Initialize Simple XML Serializer with custom converters
            RegistryMatcher matcher = new RegistryMatcher();
            matcher.bind(UUID.class, UUIDTransform.class);
            matcher.bind(Instant.class, InstantTransform.class);
            matcher.bind(UserIdentity.class, UserIdentityTransform.class); // Register UserIdentity transformer
            
            // Use TreeStrategy instead of the default for better handling of complex types
            Strategy strategy = new TreeStrategy();
            this.xmlSerializer = new Persister(strategy, matcher);
            
            Log.i(TAG, "SimpleXML Serializer initialized successfully with UUID, Instant, and UserIdentity transformers using TreeStrategy");
        } catch (Exception e) {
            Log.e(TAG, "SimpleXML Serializer initialization failed", e);
            throw new RuntimeException("SimpleXML initialization failed", e);
        }

        // Get application context
        this.context = FileStorageConfig.getContext();

        // Initialize object storage based on constant
        if (USE_MINIO_STORAGE) {
            this.objectStorage = new MinioStorageRepository();
            Log.i(TAG, "Using MinioStorageRepository");
        } else {
            this.objectStorage = new LocalStorageRepository();
            Log.i(TAG, "Using LocalStorageRepository");
        }
    }

    @Override
    public <T> boolean write(UUID uuid, T data) {
        return write(uuid, data, FileType.JSON); // Default to JSON format
    }

    /**
     * Write data to storage with specified format
     * 
     * @param <T> Type of data to store
     * @param uuid Unique identifier for the data
     * @param data Data to store
     * @param fileType Storage format (FileType.JSON or FileType.XML)
     * @return true if operation was successful, false otherwise
     * @throws IllegalArgumentException if data is null or format is not supported
     * @author Zerun Li @u8014096
     */
    public <T> boolean write(UUID uuid, T data, FileType fileType) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        if (fileType != FileType.JSON && fileType != FileType.XML) {
            throw new IllegalArgumentException("Structured data only supports JSON or XML formats");
        }

        boolean isXml = (fileType == FileType.XML);
        
        // Check before XML serialization
        if (isXml && !isXmlSerializable(data)) {
            Log.w(TAG, "Detected object that may not be serializable with SimpleXML, automatically switching to JSON format");
            isXml = false;
            fileType = FileType.JSON;
        }
        
        String fileExtension = isXml ? ".xml" : ".json";
        String filePath = FileStorageConfig.getDataDirectory() + File.separator + uuid.toString() + fileExtension;
        File file = new File(filePath); // Mainly used to get the filename

        ByteArrayOutputStream baos = null;
        Writer writer = null;
        
        try {
            byte[] dataBytes;
            baos = new ByteArrayOutputStream();
            
            if (isXml) {
                // Use Simple XML for serialization
                writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
                
                if (data instanceof ArrayList) {
                    try {
                        // Wrap ArrayList before serialization
                        ArrayListWrapper<?> wrapper = new ArrayListWrapper<>((ArrayList<?>) data);
                        xmlSerializer.write(wrapper, writer);
                        Log.d(TAG, "Successfully serialized ArrayList as XML, UUID: " + uuid);
                    } catch (Exception e) {
                        Log.e(TAG, "ArrayList XML serialization failed: " + e.getMessage(), e);
                        throw e;
                    }
                } else {
                    try {
                        // Directly serialize other types
                        xmlSerializer.write(data, writer);
                        Log.d(TAG, "Successfully serialized data as XML, UUID: " + uuid);
                    } catch (Exception e) {
                        Log.e(TAG, "XML serialization failed, type: " + data.getClass().getName() + ", error: " + e.getMessage(), e);
                        throw e;
                    }
                }
                
                writer.flush(); // Ensure all data is written
                dataBytes = baos.toByteArray();
            } else {
                // Use Gson for serialization
                try {
                    // Use safe method to serialize data
                    String jsonData;
                    if (data instanceof ArrayList) {
                        // Special handling for ArrayList and collection types
                        if (((ArrayList<?>) data).isEmpty()) {
                            jsonData = "[]"; // Empty array
                        } else {
                            // For ArrayList, use type token
                            jsonData = gson.toJson(data);
                        }
                    } else {
                        // Serialize normal objects
                        jsonData = gson.toJson(data); 
                    }
                    dataBytes = jsonData.getBytes(StandardCharsets.UTF_8);
                    Log.d(TAG, "Successfully serialized data as JSON, UUID: " + uuid);
                } catch (Exception e) {
                    Log.e(TAG, "JSON serialization failed, type: " + data.getClass().getName() + ", error: " + e.getMessage(), e);
                    throw e;
                }
            }

            ObjectFileInfo fileInfo = ObjectFileInfo.builder(
                    uuid,
                    file.getName(), // Use filename with extension
                    dataBytes.length,
                    fileType, // Use provided file type
                    Instant.now(),
                    1) // Initial version is 1
                    .withModifiedTime(Instant.now())
                    .build();

            objectStorage.saveFile(fileInfo, new ByteArrayInputStream(dataBytes));
            Log.i(TAG, "Data write successful, UUID: " + uuid + ", format: " + fileExtension);
            return true;
        } catch (ObjectStorageException e) {
            Log.e(TAG, "Data write failed (object storage exception): " + uuid, e);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Data write failed (serialization exception): " + uuid, e);
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
                if (baos != null) {
                    baos.close();
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to close streams", e);
            }
        }
    }

    @Override
    public <T> T read(UUID uuid, java.lang.reflect.Type type) {
        if (uuid == null) {
            Log.e(TAG, "Read failed: UUID is null");
            return null;
        }
        
        if (type == null) {
            Log.e(TAG, "Read failed: Type is null");
            return null;
        }

        // Note: SimpleXML typically requires Class<T> rather than Type
        if (!(type instanceof Class<?>) && type.toString().contains("ArrayList")) {
            Log.d(TAG, "Detected ArrayList type, will use special handling: " + type);
        } else if (!(type instanceof Class<?>)) {
            Log.w(TAG, "SimpleXML may not handle complex generic types: " + type);
        }

        Log.d(TAG, "Attempting to read data, UUID: " + uuid);
        
        InputStream inputStream = null;
        Reader reader = null;
        
        try {
            // First get file info to determine file type
            Optional<ObjectFileInfo> fileInfoOpt = objectStorage.getFileInfo(uuid);
            if (!fileInfoOpt.isPresent()) {
                Log.e(TAG, "Unable to get file info: " + uuid);
                return null;
            }
            
            ObjectFileInfo fileInfo = fileInfoOpt.get();
            FileType fileType = fileInfo.getFileType();
            
            // Check if it's a valid structured data type
            boolean isXml = (fileType == FileType.XML);
            boolean isJson = (fileType == FileType.JSON);
            
            if (!isXml && !isJson) {
                Log.e(TAG, "Unsupported file type: " + fileType + " for UUID: " + uuid);
                return null;
            }
            
            inputStream = objectStorage.loadFile(uuid);
            if (inputStream == null) {
                Log.e(TAG, "Unable to read file content: " + uuid);
                return null;
            }

            // Check if requesting List<User> or List<Credential> type
            boolean isCredentialList = false;
            boolean isUserList = false;
            
            if (type instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) type;
                java.lang.reflect.Type rawType = paramType.getRawType();
                
                if ((rawType.equals(List.class) || rawType.equals(ArrayList.class)) 
                        && paramType.getActualTypeArguments().length > 0) {
                    java.lang.reflect.Type elemType = paramType.getActualTypeArguments()[0];
                    String typeName = elemType.toString();
                    isCredentialList = typeName.contains("Credential");
                    isUserList = typeName.contains("User");
                    
                    Log.d(TAG, "Detected list type: " + typeName);
                }
            }

            T data;
            // If XML format and reading Credential list, try to convert to JSON first
            if (isXml && isCredentialList) {
                Log.w(TAG, "Detected reading Credential list from XML file, trying to process via JSON format");
                // Read entire XML content
                byte[] xmlBytes = readAllBytes(inputStream);
                
                try {
                    // Try using JSON processing
                    String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                    // This might need XML to JSON conversion logic, currently using JSON deserialization
                    data = gson.fromJson(xmlContent, type);
                    Log.d(TAG, "Successfully deserialized Credential list via JSON, UUID: " + uuid);
                    return data;
                } catch (Exception e) {
                    Log.w(TAG, "JSON processing of XML Credential list failed, trying standard XML handling: " + e.getMessage());
                    inputStream = new ByteArrayInputStream(xmlBytes);
                }
            }
            
            if (isXml) {
                try {
                    // Convert inputStream to byte array for possible multiple reads
                    byte[] xmlBytes = readAllBytes(inputStream);
                    
                    // Use Simple XML for deserialization
                    if (type instanceof Class<?>) {
                        // For regular classes, deserialize directly
                        @SuppressWarnings("unchecked")
                        Class<T> clazz = (Class<T>) type;
                        data = xmlSerializer.read(clazz, new ByteArrayInputStream(xmlBytes));
                        Log.d(TAG, "Successfully deserialized data from XML, UUID: " + uuid);
                    } else if (type instanceof ParameterizedType) {
                        // Handle generic types
                        ParameterizedType paramType = (ParameterizedType) type;
                        java.lang.reflect.Type rawType = paramType.getRawType();
                        
                        // Check if it's List or ArrayList
                        if (rawType.equals(List.class) || rawType.equals(ArrayList.class)) {
                            try {
                                // Use helper method to handle List types
                                data = (T) deserializeList(new ByteArrayInputStream(xmlBytes), paramType);
                                Log.d(TAG, "Successfully deserialized generic List from XML, UUID: " + uuid);
                            } catch (Exception e) {
                                // Try to parse error message, check if Credential related error
                                if (e.getMessage() != null && e.getMessage().contains("Credential")) {
                                    Log.w(TAG, "Detected Credential deserialization error, trying conversion strategy");
                                    // Try using JSON format
                                    String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                                    try {
                                        data = safeFromJson(xmlContent, type);
                                        if (data != null) {
                                            Log.d(TAG, "Successfully deserialized using JSON conversion, UUID: " + uuid);
                                            return data;
                                        }
                                    } catch (Exception jsonEx) {
                                        Log.e(TAG, "JSON conversion attempt also failed: " + jsonEx.getMessage(), jsonEx);
                                    }
                                }
                                Log.e(TAG, "List deserialization failed: " + e.getMessage(), e);
                                throw e;
                            }
                        } else {
                            Log.e(TAG, "Unsupported parameterized generic type: " + type);
                            throw new UnsupportedOperationException("Unsupported parameterized generic type: " + type);
                        }
                    } else {
                        Log.e(TAG, "Unsupported type: " + type + " (" + type.getClass().getName() + ")");
                        throw new UnsupportedOperationException("Unsupported type: " + type);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "XML deserialization failed, type: " + type + ", error: " + e.getMessage(), e);
                    throw e;
                }
            } else if (isJson) {
                try {
                    // Use Gson for deserialization
                    byte[] jsonBytes = readAllBytes(inputStream);
                    String jsonContent = new String(jsonBytes, StandardCharsets.UTF_8);
                    reader = new InputStreamReader(new ByteArrayInputStream(jsonBytes), StandardCharsets.UTF_8);
                    
                    // Use safe JSON deserialization
                    data = safeFromJson(jsonContent, type);
                    if (data != null) {
                        Log.d(TAG, "Successfully deserialized data from JSON, UUID: " + uuid);
                    } else {
                        Log.w(TAG, "JSON deserialization returned null, UUID: " + uuid);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "JSON deserialization failed, type: " + type + ", error: " + e.getMessage(), e);
                    throw e;
                }
            } else {
                throw new IllegalArgumentException("Unsupported file type: " + fileType);
            }
            
            return data;

        } catch (ObjectStorageException e) {
            Log.e(TAG, "Error reading file (object storage exception): " + uuid, e);
            return null;
        } catch (JsonSyntaxException | JsonIOException e) {
            Log.e(TAG, "JSON processing error: " + uuid, e);
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Error occurred while reading data: " + uuid, e);
            e.printStackTrace();
            return null;
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to close streams", e);
            }
        }
    }

    @Override
    public boolean delete(UUID uuid) {
        if (uuid == null) {
            Log.e(TAG, "Delete failed: UUID is null");
            return false;
        }
        
        try {
            // Check if file exists
            if (objectStorage.fileExists(uuid)) {
                // Perform deletion
                boolean deleted = objectStorage.deleteFile(uuid);
                Log.d(TAG, "File deletion result, UUID: " + uuid + ", result: " + deleted);
                return deleted;
            } else {
                Log.w(TAG, "File does not exist, cannot delete: " + uuid);
                return false;
            }
        } catch (ObjectStorageException e) {
            Log.e(TAG, "Error deleting file: " + uuid, e);
            return false;
        }
    }

    // --- Gson Type Adapters ---
    /**
     * JSON adapter for Instant type
     * 
     * @author Zerun Li @u8014096
     */
    private static class InstantTypeAdapter implements com.google.gson.JsonSerializer<Instant>,
                                                    com.google.gson.JsonDeserializer<Instant> {
        /**
         * Serialize Instant to JSON
         */
        @Override
        public com.google.gson.JsonElement serialize(Instant src, java.lang.reflect.Type typeOfSrc,
                                                  com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        /**
         * Deserialize Instant from JSON
         */
        @Override
        public Instant deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
                                 com.google.gson.JsonDeserializationContext context)
                                 throws com.google.gson.JsonParseException {
            return Instant.parse(json.getAsString());
        }
    }

    /**
     * JSON adapter for UUID type
     * 
     * @author Zerun Li @u8014096
     */
    private static class UUIDTypeAdapter implements com.google.gson.JsonSerializer<UUID>,
            com.google.gson.JsonDeserializer<UUID> {
        /**
         * Serialize UUID to JSON
         */
        @Override
        public com.google.gson.JsonElement serialize(UUID src, java.lang.reflect.Type typeOfSrc,
                                                     com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.toString());
        }

        /**
         * Deserialize UUID from JSON
         */
        @Override
        public UUID deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
                                com.google.gson.JsonDeserializationContext context)
                throws com.google.gson.JsonParseException {
            return UUID.fromString(json.getAsString());
        }
    }

    /**
     * Helper method to read all bytes from an input stream
     * 
     * @param inputStream The input stream to read from
     * @return Byte array containing all data
     * @throws Exception If reading fails
     * @author Zerun Li @u8014096
     */
    private byte[] readAllBytes(InputStream inputStream) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int bytesRead;
        byte[] data = new byte[4096]; // 4KB buffer
        
        while ((bytesRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }
        
        buffer.flush();
        return buffer.toByteArray();
    }

    /**
     * Enhanced deserialize method to support different generic list types
     * 
     * @param <T> The return type
     * @param <E> The list element type
     * @param inputStream The input stream containing serialized data
     * @param paramType The parameterized type information
     * @return Deserialized ArrayList
     * @throws Exception If deserialization fails
     * @author Zerun Li @u8014096
     */
    @SuppressWarnings("unchecked")
    private <T, E> ArrayList<E> deserializeList(InputStream inputStream, ParameterizedType paramType) throws Exception {
        try {
            // Read all XML content
            byte[] xmlBytes = readAllBytes(inputStream);
            
            // Get element type
            java.lang.reflect.Type[] typeArguments = paramType.getActualTypeArguments();
            if (typeArguments.length == 0) {
                Log.w(TAG, "Unable to get generic parameter type");
                throw new IllegalArgumentException("Unable to get List element type");
            }
            
            java.lang.reflect.Type elementType = typeArguments[0];
            String elemTypeName = elementType.toString();
            Log.d(TAG, "Attempting to deserialize type: " + elemTypeName);
            
            // Check if special handling is needed for Credential type
            if (elemTypeName.contains("Credential")) {
                Log.d(TAG, "Detected Credential type, attempting to use JSON processing");
                String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                ArrayList<E> jsonResult = (ArrayList<E>) safeFromJson(xmlContent, paramType);
                if (jsonResult != null) {
                    Log.d(TAG, "Successfully processed Credential list using JSON");
                    return jsonResult;
                }
            }
            
            // Read from XML as generic ArrayList
            try {
                ArrayListWrapper<?> wrapper = xmlSerializer.read(ArrayListWrapper.class, new ByteArrayInputStream(xmlBytes));
                if (wrapper == null) {
                    Log.w(TAG, "XML deserialization failed: ArrayListWrapper is null");
                    return new ArrayList<>();
                }
                
                ArrayList<?> genericList = wrapper.getItems();
                
                // If list is empty, return directly
                if (genericList == null || genericList.isEmpty()) {
                    Log.d(TAG, "Deserialized list is empty");
                    return new ArrayList<>();
                }
                
                // Compare element type and actual list element type
                Object firstElement = genericList.get(0);
                
                if (firstElement != null) {
                    Log.d(TAG, "List element type: " + elementType + ", actual element type: " + firstElement.getClass().getName());
                    
                    // Check if element is of expected type
                    String expectedTypeName = elementType.toString();
                    if (expectedTypeName.contains(".")) {
                        expectedTypeName = expectedTypeName.substring(expectedTypeName.lastIndexOf('.') + 1);
                    }
                    if (expectedTypeName.contains("<")) {
                        expectedTypeName = expectedTypeName.substring(0, expectedTypeName.indexOf('<'));
                    }
                    
                    String actualTypeName = firstElement.getClass().getSimpleName();
                    if (!actualTypeName.equals(expectedTypeName)) {
                        Log.w(TAG, "Warning: Actual element type (" + actualTypeName + ") does not match expected type (" + expectedTypeName + ")");
                    }
                } else {
                    Log.d(TAG, "List element type: " + elementType + ", actual element is null");
                }
                
                return (ArrayList<E>) genericList;
            } catch (Exception e) {
                Log.e(TAG, "SimpleXML list deserialization failed: " + e.getMessage(), e);
                
                // Try to read XML content
                String xmlContent = new String(xmlBytes, StandardCharsets.UTF_8);
                Log.d(TAG, "XML preview: " + (xmlContent.length() > 100 ? xmlContent.substring(0, 100) + "..." : xmlContent));
                
                // Check if missing root element
                if (!xmlContent.trim().startsWith("<") || !xmlContent.contains("<list>")) {
                    Log.w(TAG, "Attempting to fix XML missing root element");
                    xmlContent = "<list>" + xmlContent + "</list>";
                    xmlBytes = xmlContent.getBytes(StandardCharsets.UTF_8);
                    
                    try {
                        ArrayListWrapper<?> wrapper = xmlSerializer.read(ArrayListWrapper.class, new ByteArrayInputStream(xmlBytes));
                        if (wrapper != null) {
                            ArrayList<?> genericList = wrapper.getItems();
                            Log.d(TAG, "Successfully deserialized using fixed XML");
                            return (ArrayList<E>) genericList;
                        }
                    } catch (Exception ex) {
                        Log.e(TAG, "Deserialization still failed after fixing XML: " + ex.getMessage(), ex);
                    }
                }
                
                // Try using JSON for deserialization
                try {
                    ArrayList<E> result = (ArrayList<E>) safeFromJson(xmlContent, paramType);
                    if (result != null) {
                        Log.d(TAG, "Successfully deserialized using JSON");
                        return result;
                    }
                } catch (Exception jsonEx) {
                    Log.e(TAG, "JSON deserialization also failed: " + jsonEx.getMessage(), jsonEx);
                }
                
                throw e;
            }
        } catch (Exception e) {
            Log.e(TAG, "deserializeList failed: " + e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * Check if an object can be serialized to XML before writing
     * 
     * @param data Object to check
     * @return true if object can be serialized by SimpleXML
     * @author Zerun Li @u8014096
     */
    private boolean isXmlSerializable(Object data) {
        if (data == null) {
            return false;
        }
        
        // Check if it's a basic collection type
        if (data instanceof ArrayList) {
            ArrayList<?> list = (ArrayList<?>) data;
            if (list.isEmpty()) {
                return true; // Empty lists can be serialized
            }
            
            // Check if first element is serializable
            Object firstItem = list.get(0);
            if (firstItem == null) {
                return true; // null elements can be serialized
            }
            
            return hasDefaultConstructor(firstItem.getClass());
        }
        
        // Check if class has a no-args constructor
        Class<?> clazz = data.getClass();
        return hasDefaultConstructor(clazz);
    }
    
    /**
     * Check if a class has a no-args constructor
     * 
     * @param clazz Class to check
     * @return true if class has a no-args constructor
     * @author Zerun Li @u8014096
     */
    private boolean hasDefaultConstructor(Class<?> clazz) {
        try {
            // Try to get no-args constructor
            clazz.getDeclaredConstructor();
            return true;
        } catch (NoSuchMethodException e) {
            Log.w(TAG, "Class " + clazz.getName() + " lacks a no-args constructor, may not be serializable through SimpleXML");
            return false;
        }
    }

    /**
     * Safely deserialize JSON to generic type
     * 
     * @param <T> The type to deserialize to
     * @param json JSON string to deserialize
     * @param type Target type information
     * @return Deserialized object or null if deserialization fails
     * @author Zerun Li @u8014096
     */
    @SuppressWarnings("unchecked")
    private <T> T safeFromJson(String json, java.lang.reflect.Type type) {
        try {
            // Handle empty JSON directly
            if (json == null || json.trim().isEmpty() || json.equals("null")) {
                Log.w(TAG, "JSON is empty, returning null");
                return null;
            }
            
            // Check if JSON is array format but type is not a collection
            boolean isJsonArray = json.trim().startsWith("[");
            boolean isCollectionType = false;
            
            if (type instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) type;
                java.lang.reflect.Type rawType = paramType.getRawType();
                isCollectionType = List.class.isAssignableFrom((Class<?>) rawType) || 
                                  ArrayList.class.isAssignableFrom((Class<?>) rawType);
            }
            
            // Special handling needed if JSON is array but type is not collection
            if (isJsonArray && !isCollectionType) {
                Log.w(TAG, "JSON is array but requested type is not a collection: " + type);
                // Can return null or try to convert first element
                return null;
            }
            
            // Use TypeToken to handle generics
            if (type instanceof ParameterizedType) {
                Log.d(TAG, "Using TypeToken to handle generic type: " + type);
                return gson.fromJson(json, type);
            }
            
            // Normal type
            return gson.fromJson(json, type);
        } catch (Exception e) {
            Log.e(TAG, "JSON deserialization failed: " + e.getMessage(), e);
            return null;
        }
    }
}

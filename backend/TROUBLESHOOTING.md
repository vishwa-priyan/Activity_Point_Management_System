# Troubleshooting Build Errors

## Issue: Lombok Not Generating Getters/Setters

If you're getting errors like "cannot find symbol: method getXxx()", it means Lombok annotations aren't being processed.

### Solution 1: Install Lombok Plugin in Your IDE

**For IntelliJ IDEA:**
1. Go to `File` → `Settings` → `Plugins`
2. Search for "Lombok"
3. Install the Lombok plugin
4. Restart IntelliJ
5. Go to `File` → `Settings` → `Build, Execution, Deployment` → `Compiler` → `Annotation Processors`
6. Check "Enable annotation processing"
7. Click OK and rebuild

**For Eclipse:**
1. Download lombok.jar from https://projectlombok.org/download
2. Run: `java -jar lombok.jar`
3. Select your Eclipse installation
4. Restart Eclipse

**For VS Code:**
1. Install "Lombok Annotations Support for VS Code" extension
2. Reload VS Code

### Solution 2: Enable Annotation Processing in Maven

If you're building from command line, ensure annotation processing is enabled. The pom.xml should already be configured, but you can verify by running:

```bash
mvn clean compile -X | grep -i lombok
```

### Solution 3: Manual Workaround (If Lombok Still Doesn't Work)

If Lombok still doesn't work, you can manually add getters/setters or use a different approach. However, this is not recommended as it requires modifying all model classes.

### Solution 4: Verify Java Version

Ensure you're using Java 17:
```bash
java -version
```

Should show: `openjdk version "17"` or similar.

### Solution 5: Clean and Rebuild

Try a complete clean rebuild:
```bash
mvn clean
mvn clean install
```

### Solution 6: Check Maven Configuration

Ensure your Maven is properly configured and can download dependencies:
```bash
mvn dependency:resolve
```

If you continue to have issues, the problem might be with your IDE's annotation processing. Make sure to:
1. Install Lombok plugin
2. Enable annotation processing
3. Restart your IDE
4. Rebuild the project


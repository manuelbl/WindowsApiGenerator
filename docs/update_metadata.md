# Update Metadata

The metadata consists of two `.winmd` files, published in separate NuGet packages.
They reference each other's types, so update both together.

## Win32 metadata

- Go to https://www.nuget.org/packages/Microsoft.Windows.SDK.Win32Metadata
- Copy the "Download package" link on the right hand side of the page
- Execute:
    ```bash
    curl -L -o win32metadata.zip <download-link>
    unzip -p win32metadata.zip Windows.Win32.winmd > windowsapi-code-generator/src/main/resources/Windows.Win32.winmd
    rm win32metadata.zip
    ```

## Direct3D 12 metadata

- Go to https://www.nuget.org/packages/Microsoft.Direct3D.D3D12
- Copy the "Download package" link on the right hand side of the page
- Execute:
    ```bash
    curl -L -o direct3d.zip <download-link>
    unzip -p direct3d.zip metadata/Microsoft.Direct3D.D3D12.winmd > windowsapi-code-generator/src/main/resources/Microsoft.Direct3D.D3D12.winmd
    rm direct3d.zip
    ```

## Test

- Run the unit tests
    ```bash
    cd windowsapi-code-generator
    mvn clean install
    ```
- Change the unit tests if necessary (e.g. total number of generated files)
- Run the full build: generate the code for the entire Windows API and compile it
  (needs additional memory to compile the more than 30,000 files)
    ```bash
    cd windowsapi-code-generator
    rm -rf ../integration-tests/full-build/src/main/java
    CP=$(mvn -q dependency:build-classpath -Dmdep.outputFile=/dev/stdout -Dmdep.includeScope=test)
    java -cp target/classes:target/test-classes:$CP net.codecrete.windowsapi.special.FullBuild ../integration-tests/full-build/src/main/java
    cd ../integration-tests/full-build
    MAVEN_OPTS="-Xmx8g -Xss16m" mvn clean compile
    ```

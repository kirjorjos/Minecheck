package net.minecheck.gradle;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SuitePathTest {

  private static final String CLIENT_STARTED =
      "INFO: Minecheck script started: coordinator.lua (client)\n";
  private static final String SERVER_STARTED =
      "INFO: Minecheck script started: server-wait-stop.lua (dedicated server)\n";

  @TempDir Path tmp;

  @Test
  void integratedShapePassesWithoutAServerLog() throws IOException {
    Path clientLog = write("client/logs/client-client.log", CLIENT_STARTED);
    assertNull(SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), false));
  }

  @Test
  void integratedShapeIgnoresAServerLogFromAnOlderRun() throws IOException {
    Path clientLog = write("client/logs/client-client.log", CLIENT_STARTED);
    Path serverLog = write("server/logs/server.log", SERVER_STARTED);
    Files.setLastModifiedTime(serverLog, FileTime.fromMillis(System.currentTimeMillis() - 60_000));
    assertNull(SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), false));
  }

  @Test
  void integratedShapeFailsWhenADedicatedServerRan() throws IOException {
    Path clientLog = write("client/logs/client-client.log", CLIENT_STARTED);
    Path serverLog = write("server/logs/server.log", SERVER_STARTED);
    Files.setLastModifiedTime(
        serverLog, FileTime.fromMillis(Files.getLastModifiedTime(clientLog).toMillis() + 1_000));
    String mismatch = SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), false);
    assertTrue(mismatch != null && mismatch.contains("a dedicated server launched"), mismatch);
  }

  @Test
  void dedicatedShapePassesWhenBothSidesRanTheirScripts() throws IOException {
    Path clientLog = write("client/logs/client.log", CLIENT_STARTED);
    write("server/logs/server.log", SERVER_STARTED);
    assertNull(SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), true));
  }

  @Test
  void dedicatedShapeFailsWithoutAServerScript() throws IOException {
    Path clientLog = write("client/logs/client.log", CLIENT_STARTED);
    String mismatch = SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), true);
    assertTrue(mismatch != null && mismatch.contains("no server script ran"), mismatch);
  }

  @Test
  void dedicatedShapeFailsWhenTheServerLogShowsAClientScript() throws IOException {
    Path clientLog = write("client/logs/client.log", CLIENT_STARTED);
    write("server/logs/server.log", CLIENT_STARTED);
    String mismatch = SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), true);
    assertTrue(mismatch != null && mismatch.contains("not a server one"), mismatch);
  }

  @Test
  void aClientLogWithoutTheStartLineFailsEitherShape() throws IOException {
    Path clientLog =
        write("client/logs/client.log", "INFO: Starting integrated minecraft server\n");
    String integrated = SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), false);
    assertTrue(integrated != null && integrated.contains("no script start line"), integrated);
    String dedicated = SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), true);
    assertTrue(dedicated != null && dedicated.contains("no script start line"), dedicated);
  }

  @Test
  void theLastStartLineDecidesTheSide() throws IOException {
    Path clientLog =
        write(
            "client/logs/client.log",
            SERVER_STARTED
                + "INFO: Minecheck script finished: server-wait-stop.lua\n"
                + CLIENT_STARTED);
    assertNull(SuitePath.mismatch(clientLog, tmp.resolve("server/logs"), false));
  }

  private Path write(String relative, String text) throws IOException {
    Path file = tmp.resolve(relative);
    Files.createDirectories(file.getParent());
    Files.writeString(file, text, StandardCharsets.UTF_8);
    return file;
  }
}

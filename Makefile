# -----------------------------------------------------------------------------
# Antigravity Drink Distribution System — Mombasa Branch
# -----------------------------------------------------------------------------

# --- Configuration ---
JAVA       = java
JAVAC      = javac
SRC_DIR    = .
BIN_DIR    = bin
LIB_DIR    = .
JDBC_JAR   = mysql-connector-j-9.6.0.jar
CP         = "$(BIN_DIR):$(JDBC_JAR)"

# --- Source Files ---
SOURCES = $(shell find $(SRC_DIR) -name "*.java")

# --- Targets ---

.PHONY: all compile clean client

all: compile

compile:
	@mkdir -p $(BIN_DIR)
	@$(JAVAC) -d $(BIN_DIR) -cp $(JDBC_JAR) $(SOURCES)
	@echo "[SUCCESS] Project compiled to $(BIN_DIR)/"

# Run the Mombasa Branch Client
client:
	@$(JAVA) -cp $(CP) clients.MombasaClient

# Run the Antigravity Web Bridge
bridge: compile
	@$(JAVA) -cp $(CP) services.BridgeServer

# Update database with new drink varieties
update-data: compile
	@$(JAVA) -cp $(CP) database.DataUpdater

clean:
	@rm -rf $(BIN_DIR)
	@echo "[CLEANED] Build artifacts removed."

help:
	@echo "Available targets:"
	@echo "  make compile  - Compile all Java source files"
	@echo "  make client   - Start the Mombasa Branch Client"
	@echo "  make clean    - Remove build artifacts"

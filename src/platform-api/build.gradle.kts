plugins { java }

// Resolved alongside :common, so it carries the same 21 target; see the note there.
java {
  toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21
}

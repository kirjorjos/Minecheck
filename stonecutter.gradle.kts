plugins { id("dev.kikugie.stonecutter") }

// The node whose state the committed sources are written in. Stonecutter rewrites this line when
// you switch versions; keep the marker comment so its switch task can find it.
stonecutter active "1.21.4-fabric" /* [SC] DO NOT EDIT */

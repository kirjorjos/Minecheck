// The active node of the tree, and the only one nothing builds.
//
// Stonecutter never preprocesses the active node: it assumes the root `src/` already holds that
// version's code, which is true while the working tree is switched and false on a fresh checkout,
// where `src/` carries the `//? if` guards. Naming this decoy as `vcs` in `versions.json` puts that
// assumption on a project no build reaches, so every node that does build - `1.21.4-fabric`
// included - is an ordinary non-active node and compiles Stonecutter's processed copy of `src/`.
//
// It holds no sources and applies no loader: switching to it only tells Stonecutter which version
// the working tree should be written in, and the code that is edited still belongs to the 1.21.4
// fabric node.

plugins { java }

java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }

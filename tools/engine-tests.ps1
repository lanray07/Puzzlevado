$ErrorActionPreference='Stop'
$repo="$HOME/.gradle/caches/modules-2/files-2.1"
$classpath=foreach($a in 'org.jetbrains.kotlin/kotlin-compiler-embeddable/2.1.20','org.jetbrains.kotlin/kotlin-stdlib/2.1.20','org.jetbrains.kotlin/kotlin-script-runtime/2.1.20','org.jetbrains.kotlin/kotlin-reflect/*','org.jetbrains.intellij.deps/trove4j/*','org.jetbrains.kotlinx/kotlinx-coroutines-core-jvm/*','org.jetbrains/annotations/*','junit/junit/4.13.2','org.hamcrest/hamcrest-core/*'){
 (Get-ChildItem "$repo/$a/*/*.jar" | Select-Object -Last 1).FullName
}
$cp=$classpath -join ';'
java -cp $cp org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -cp $cp -d .local/tests app/src/main/java/com/puzzlevado/game/Engine.kt app/src/test/java/com/puzzlevado/game/EngineTest.kt
if($LASTEXITCODE -eq 0){ java -cp "$cp;.local/tests" org.junit.runner.JUnitCore com.puzzlevado.game.EngineTest }
/*
 * VocabularyTrainer.exe - a tiny Windows launcher.
 *
 * It starts the bundled Java runtime with the app's jars:
 *   runtime\bin\javaw.exe -cp "lib\*" app.vocab.Launcher
 * Both folders are found next to the .exe, so the app folder can live anywhere.
 *
 * Built on Linux with MinGW, see build-exe.sh in this folder.
 */
#ifndef UNICODE
#define UNICODE
#endif
#ifndef _UNICODE
#define _UNICODE
#endif
#include <windows.h>
#include <wchar.h>

#define APP_TITLE L"Vocabulary Trainer"

static void fail(const wchar_t *message) {
    MessageBoxW(NULL, message, APP_TITLE, MB_OK | MB_ICONERROR);
}

int WINAPI wWinMain(HINSTANCE instance, HINSTANCE previous, PWSTR args, int show) {
    (void) instance; (void) previous; (void) show;

    /* Folder of this .exe */
    wchar_t dir[MAX_PATH];
    DWORD length = GetModuleFileNameW(NULL, dir, MAX_PATH);
    if (length == 0 || length >= MAX_PATH) {
        fail(L"Couldn't find the program folder.");
        return 1;
    }
    wchar_t *slash = wcsrchr(dir, L'\\');
    if (slash) {
        *slash = L'\0';
    }

    wchar_t javaw[MAX_PATH + 64];
    swprintf(javaw, MAX_PATH + 64, L"%ls\\runtime\\bin\\javaw.exe", dir);
    if (GetFileAttributesW(javaw) == INVALID_FILE_ATTRIBUTES) {
        fail(L"The 'runtime' folder is missing.\n\n"
             L"Keep VocabularyTrainer.exe together with the 'runtime' and 'lib' folders.\n"
             L"If you opened it from inside a zip file, extract the zip first.");
        return 1;
    }

    /* "...\javaw.exe" -Dfile.encoding=UTF-8 -cp "...\lib\*" app.vocab.Launcher <args> */
    wchar_t command[4 * MAX_PATH + 1024];
    swprintf(command, sizeof(command) / sizeof(command[0]),
             L"\"%ls\" -Dfile.encoding=UTF-8 -cp \"%ls\\lib\\*\" app.vocab.Launcher %ls",
             javaw, dir, args ? args : L"");

    STARTUPINFOW startup;
    PROCESS_INFORMATION process;
    ZeroMemory(&startup, sizeof(startup));
    startup.cb = sizeof(startup);
    ZeroMemory(&process, sizeof(process));

    if (!CreateProcessW(javaw, command, NULL, NULL, FALSE, 0, NULL, dir, &startup, &process)) {
        fail(L"Vocabulary Trainer couldn't start Java.");
        return 1;
    }
    CloseHandle(process.hThread);
    CloseHandle(process.hProcess);
    return 0;
}

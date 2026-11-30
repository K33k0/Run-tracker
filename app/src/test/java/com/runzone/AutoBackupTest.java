package com.runzone;

import static org.junit.Assert.*;
import org.junit.Test;

public class AutoBackupTest {
    @Test public void dailyFileNamesSortByDateAndAreRecognised(){
        String name=AutoBackup.fileName(System.currentTimeMillis());
        assertTrue(name,AutoBackup.isBackupName(name));
        assertTrue("RunZone backup 2026-11-30.zip".compareTo("RunZone backup 2026-12-01.zip")<0);
    }
    @Test public void leavesOtherFilesAlone(){
        assertFalse(AutoBackup.isBackupName("runzone-backup-2026-11-30.zip"));
        assertFalse(AutoBackup.isBackupName("RunZone backup 2026-11-30.zip.bak"));
        assertFalse(AutoBackup.isBackupName("RunZone backup 2026-11-30 (1).zip"));
        assertFalse(AutoBackup.isBackupName(null));
    }
}

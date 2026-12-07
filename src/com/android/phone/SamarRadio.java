/*
 * SPDX-FileCopyrightText: The Yasvara Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.phone;

import android.os.Binder;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;

import com.android.server.yasvara.samar.IYasvaraSamar;

/** Asks system_server whether cell identity is withheld from an app. */
final class SamarRadio {
    private static volatile IYasvaraSamar sService;

    private SamarRadio() {}

    static boolean hides(int uid) {
        if (UserHandle.getAppId(uid) < Process.FIRST_APPLICATION_UID) return false;
        IYasvaraSamar service = sService;
        if (service == null) {
            IBinder binder = ServiceManager.getService("yasvara_samar");
            if (binder == null) return false;
            service = IYasvaraSamar.Stub.asInterface(binder);
            sService = service;
        }
        final long ident = Binder.clearCallingIdentity();
        try {
            return service.hidesRadio(uid);
        } catch (RemoteException | SecurityException e) {
            sService = null;
            return false;
        } finally {
            Binder.restoreCallingIdentity(ident);
        }
    }
}

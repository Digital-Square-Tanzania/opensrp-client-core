package org.smartregister.view.activity;

import android.app.Application;
import android.app.ProgressDialog;
import android.os.Build;
import android.os.Bundle;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;
import org.smartregister.Context;
import org.smartregister.CoreLibrary;
import org.smartregister.R;
import org.smartregister.login.task.RemoteLoginTask;
import org.smartregister.view.contract.BaseLoginContract;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = Build.VERSION_CODES.P)
public class BaseLoginActivityProgressTest {

    private ActivityController<TestLoginActivity> controller;
    private TestLoginActivity activity;
    private ProgressDialog dialog;
    private RemoteLoginTask loginTask;

    @Before
    public void setUp() {
        CoreLibrary.init(Context.getInstance());
        controller = Robolectric.buildActivity(TestLoginActivity.class).create().start().resume();
        activity = controller.get();
        dialog = Mockito.mock(ProgressDialog.class);
        ReflectionHelpers.setField(activity, "progressDialog", dialog);
        loginTask = new RemoteLoginTask(activity, "", "", null);
    }

    @Test
    public void cancellationAfterDestroyDoesNotDismissTheDetachedDialogAgain() {
        Mockito.when(dialog.isShowing()).thenReturn(true);
        controller.pause().stop().destroy();
        Mockito.doThrow(new IllegalArgumentException("View not attached to window manager"))
                .when(dialog).dismiss();

        ReflectionHelpers.callInstanceMethod(loginTask, "onCancelled");
        activity.showProgress(true);
        activity.updateProgressMessage("Loading");

        Mockito.verify(dialog).dismiss();
        Mockito.verify(dialog, Mockito.never()).show();
        Mockito.verify(dialog, Mockito.never()).setTitle(Mockito.any(CharSequence.class));
    }

    @Test
    public void cancellationWhileActiveStillDismissesTheProgressDialog() {
        activity.showProgress(true);
        activity.updateProgressMessage("Loading");
        ReflectionHelpers.callInstanceMethod(loginTask, "onCancelled");

        Mockito.verify(dialog).show();
        Mockito.verify(dialog).setTitle("Loading");
        Mockito.verify(dialog).dismiss();
        controller.pause().stop().destroy();
    }

    public static class TestLoginActivity extends BaseLoginActivity {
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            setTheme(R.style.AppTheme);
            super.onCreate(savedInstanceState);
        }

        @Override
        protected int getContentView() {
            return R.layout.activity_login;
        }

        @Override
        protected void initializePresenter() {
            mLoginPresenter = Mockito.mock(BaseLoginContract.Presenter.class);
        }

        @Override
        public void goToHome(boolean isRemote) {
        }
    }
}

package org.smartregister.login.interactor;

import android.app.Application;
import android.os.Build;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.util.ReflectionHelpers;
import org.robolectric.util.ReflectionHelpers.ClassParameter;
import org.smartregister.domain.LoginResponse;
import org.smartregister.login.presenter.BaseLoginPresenter;
import org.smartregister.login.task.RemoteLoginTask;
import org.smartregister.repository.AllSharedPreferences;
import org.smartregister.view.contract.BaseLoginContract;

import java.lang.ref.WeakReference;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = Build.VERSION_CODES.P)
@LooperMode(LooperMode.Mode.LEGACY)
public class BaseLoginInteractorCallbackTest {

    private BaseLoginContract.View view;
    private TestLoginPresenter presenter;
    private RemoteLoginTask task;

    @Before
    public void startRemoteLoginWithoutRunningNetworkWork() {
        Robolectric.getBackgroundThreadScheduler().pause();
        view = Mockito.mock(BaseLoginContract.View.class);
        presenter = new TestLoginPresenter(view);
        BaseLoginInteractor interactor = presenter.getInteractor();
        AllSharedPreferences preferences = Mockito.mock(AllSharedPreferences.class);
        Mockito.when(preferences.fetchBaseURL("")).thenReturn("https://example.invalid");
        Mockito.doReturn(preferences).when(interactor).getSharedPreferences();

        interactor.loginWithLocalFlag(new WeakReference<>(view), false, "test-user", "password");
        task = ReflectionHelpers.getField(interactor, "remoteLoginTask");
    }

    @After
    public void clearQueuedLoginWork() {
        Robolectric.getBackgroundThreadScheduler().reset();
    }

    @Test
    public void ignoresResultsAfterTheInteractorReleasesItsPresenter() {
        presenter.onDestroy(false);

        deliverFailedLoginResult();

        Mockito.verify(view, Mockito.never()).enableLoginButton(true);
        Mockito.verify(view, Mockito.never()).showErrorDialog(Mockito.anyString());
    }

    @Test
    public void ignoresResultsAfterAConfigurationChangeReleasesTheView() {
        presenter.onDestroy(true);

        deliverFailedLoginResult();

        Mockito.verify(view, Mockito.never()).enableLoginButton(true);
        Mockito.verify(view, Mockito.never()).showErrorDialog(Mockito.anyString());
    }

    @Test
    public void displaysFailedResultsWhileTheLoginViewIsActive() {
        deliverFailedLoginResult();

        Mockito.verify(view).enableLoginButton(true);
        Mockito.verify(view).showErrorDialog(Mockito.anyString());
    }

    private void deliverFailedLoginResult() {
        ReflectionHelpers.callInstanceMethod(task, "onPostExecute", ClassParameter.from(LoginResponse.class, null));
    }

    private static final class TestLoginPresenter extends BaseLoginPresenter {
        private TestLoginPresenter(BaseLoginContract.View view) {
            mLoginView = new WeakReference<>(view);
            mLoginInteractor = Mockito.spy(new BaseLoginInteractor(this) {
                @Override
                protected void scheduleJobsPeriodically() {
                }
            });
        }

        private BaseLoginInteractor getInteractor() {
            return (BaseLoginInteractor) mLoginInteractor;
        }

        @Override
        public void processViewCustomizations() {
        }

        @Override
        public boolean isServerSettingsSet() {
            return false;
        }
    }
}

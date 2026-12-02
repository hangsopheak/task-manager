package kh.edu.rupp.taskmanagement.auth

import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await

// what went wrong, in the app's own words, so nothing above this file sees a Firebase type
enum class AuthError { WEAK_PASSWORD, WRONG_CREDENTIALS, ACCOUNT_EXISTS, NO_CONNECTION, OTHER }

class AuthRepository {
    private val auth = Firebase.auth

    val isSignedIn: Boolean
        get() = auth.currentUser != null

    val email: String?
        get() = auth.currentUser?.email

    // null means the call worked
    suspend fun signIn(email: String, password: String): AuthError? =
        attempt(auth.signInWithEmailAndPassword(email, password))

    suspend fun createAccount(email: String, password: String): AuthError? =
        attempt(auth.createUserWithEmailAndPassword(email, password))

    fun signOut() {
        auth.signOut()
    }

    private suspend fun attempt(call: Task<AuthResult>): AuthError? {
        try {
            call.await()
            return null
        } catch (e: FirebaseAuthWeakPasswordException) {
            // caught before the next one, because it is a kind of invalid credentials too
            return AuthError.WEAK_PASSWORD
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            return AuthError.WRONG_CREDENTIALS
        } catch (e: FirebaseAuthInvalidUserException) {
            return AuthError.WRONG_CREDENTIALS
        } catch (e: FirebaseAuthUserCollisionException) {
            return AuthError.ACCOUNT_EXISTS
        } catch (e: FirebaseNetworkException) {
            return AuthError.NO_CONNECTION
        } catch (e: Exception) {
            return AuthError.OTHER
        }
    }
}

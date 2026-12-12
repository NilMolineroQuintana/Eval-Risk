package nil.eval.risk.domain.interfaces

import kotlinx.coroutines.flow.Flow
import nil.eval.risk.AppError
import nil.eval.risk.domain.model.LinkCode

interface LinkRepository {
    suspend fun createLinkCode(): LinkCode?

    fun observeClaimed(code: String): Flow<Boolean>

    fun deleteLinkCode(code: String)

    suspend fun linkWithCode(code: String): AppError

    suspend fun getLinkedSeniorUid(): String?
}

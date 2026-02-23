package com.example.webflux.service

import com.example.webflux.dto.MessageRequest
import com.example.webflux.dto.MessageResponse
import com.example.webflux.entity.MessageData
import com.example.webflux.exception.NotFoundException
import com.example.webflux.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

/**
 * SMS 관련 비즈니스 로직을 처리하는 서비스 클래스.
 *
 * @property messageRepository 데이터베이스와 상호작용하기 위한 Spring Data R2DBC 리포지토리.
 */
@Service
@Transactional
class SMSService(
    private val messageRepository: MessageRepository
) {

    /**
     * 메시지 ID를 기반으로 단일 SMS 데이터를 조회합니다.
     *
     * @param id 조회할 메시지의 고유 ID.
     * @return 조회된 SMS 데이터를 담은 [MessageResponse] DTO.
     * @throws NotFoundException 해당 ID의 데이터가 존재하지 않을 경우 발생.
     */
    suspend fun getMessageById(id: String): MessageResponse {
        return messageRepository.findById(id)?.toRes()
            ?: throw NotFoundException("해당 데이터가 조회되지 않습니다.")
    }

    /**
     * [병렬 처리 방식] 전화번호로 발송된 모든 SMS 메시지를 조회합니다.
     * Flow를 통해 데이터를 스트림 형태로 반환합니다.
     * 
     * @param phone 조회할 전화번호.).
     * @return 1000개씩 묶인 SMS 데이터 리스트의 비동기 스트림 ([Flow]<[MessageResponse]>
     */
    fun getMessageByPhone(phone: String): Flow<MessageResponse> {
        return messageRepository.findByPhone(phone)
            .map { it.toRes() }
            .buffer()
    }

    /**
     * 단건 SMS를 발송(저장)합니다.
     */
    suspend fun createMessage(request: MessageRequest): MessageResponse {
        val entity = MessageData(
            id = UUID.randomUUID().toString(),
            message = request.message,
            phone = request.phone,
        )
        return messageRepository.save(entity).toRes()
    }

    /**
     * 대량의 SMS를 발송(저장)합니다.
     * 요청 자체가 Flow(Stream)로 들어오며, 처리 결과도 Flow로 반환됩니다.
     */
    fun createBulkMessage(requests: Flow<MessageRequest>): Flow<MessageResponse> {
        val entities = requests.map { req ->
            MessageData(
                id = UUID.randomUUID().toString(),
                message = req.message,
                phone = req.phone,
            )
        }
        // saveAll은 Flow를 받아 Flow를 반환하므로 리액티브 스트림이 유지됩니다.
        return messageRepository.saveAll(entities).map { it.toRes() }
    }

    /**
     * SMS 전송 결과를 업데이트합니다.
     */
    suspend fun updateMessageResult(id: String, result: String): MessageResponse {
        val entity = messageRepository.findById(id)
            ?: throw NotFoundException("해당 데이터가 조회되지 않습니다.")

        // data class의 copy 기능을 활용한다고 가정
        val updatedEntity = entity.copy(result = result)
        return messageRepository.save(updatedEntity).toRes()
    }
}

/**
 * [MessageData] 엔티티 객체를 클라이언트에 전달하기 위한 [MessageResponse] DTO로 변환하는 확장 함수.
 *
 * @return 변환된 [MessageResponse] 객체.
 */
fun MessageData.toRes(): MessageResponse {
    return MessageResponse(
        id = this.id,
        message = this.message,
        result = this.result
    )
}

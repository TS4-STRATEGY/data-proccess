package com.bestool.dataprocessor.service

import com.bestool.dataprocessor.dto.BatisTDetalleLlamadas
import com.bestool.dataprocessor.mapper.DetalleLlamadasMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.sql.SQLException
import javax.transaction.Transactional

@Service
class TransactionalService(
    private val detalleLlamadasMapper: DetalleLlamadasMapper
) {

    private val logger = LoggerFactory.getLogger(TransactionalService::class.java)

    @Transactional
    fun guardarBatchMyBatis(batch: List<BatisTDetalleLlamadas>, fileName: String) {
        try {

            val ids = detalleLlamadasMapper.getNextDetalleLlamadaIds(batch.size)
            if (ids.size != batch.size) {
                throw IllegalStateException("No se pudieron reservar IDs suficientes para el batch de $fileName")
            }

            val itemsConId = batch.zip(ids).map { (item, id) ->
                item.copy(id = id)
            }
            detalleLlamadasMapper.insertBatch(itemsConId)

        } catch (ex: SQLException) {
            logger.error("❌ Error SQL al guardar con MyBatis: ${ex.message}")
            logger.error("Código de error: ${ex.errorCode}")
            if (ex.message?.contains("ORA-") == true) {
                logger.error("❌ ORACLE ERROR $fileName - ${ex.message}", ex)
            }
            throw ex
        } catch (ex: Exception) {
            logger.error("❌ Error general al guardar con MyBatis", ex)
            throw ex
        }
    }


}

/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.stats.services

import org.mockito.ArgumentMatchers
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatest.BeforeAndAfterEach
import org.scalatest.concurrent.{ IntegrationPatience, ScalaFutures }
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.play.PlaySpec
import play.api.http.Status.OK
import play.api.libs.json.JsNull
import uk.gov.hmrc.http.{ HeaderCarrier, HttpResponse }
import uk.gov.hmrc.mongo.lock.MongoLockRepository
import uk.gov.hmrc.play.audit.http.connector.AuditConnector
import uk.gov.hmrc.stats.connectors.ServiceConnector

import scala.concurrent.{ ExecutionContext, Future }

class StatsGeneratorServiceSpec
    extends PlaySpec with ScalaFutures with MockitoSugar with BeforeAndAfterEach with IntegrationPatience {

  override def beforeEach(): Unit = {
    when(
      mockServiceConnector.generate(ArgumentMatchers.eq("stats-collector"), ArgumentMatchers.eq("test"))(
        any[HeaderCarrier]
      )
    )
      .thenReturn(Future.successful(HttpResponse(OK, "success")))
    ()
  }

  "StatsGeneratorService" should {
    "run" in {
      statsGeneratorServiceTest.run("stats-collector", "test").futureValue mustBe JsNull
    }
  }

  val mockServiceConnector: ServiceConnector = mock[ServiceConnector]
  val mockAuditConnector: AuditConnector = mock[AuditConnector]
  val mockMongoLockRepository: MongoLockRepository = mock[MongoLockRepository]
  implicit val hc: HeaderCarrier = HeaderCarrier()
  implicit val ec: ExecutionContext = scala.concurrent.ExecutionContext.Implicits.global
  val statsGeneratorServiceTest =
    new StatsGeneratorService(mockServiceConnector, mockAuditConnector, mockMongoLockRepository)
}

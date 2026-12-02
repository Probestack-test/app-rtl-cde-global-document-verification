package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyStatusRequest
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyStatusRequest {

  private String tenantId;

  private String applicationId;

  private String consumerId;

  private String referenceTransactionId;

  public DocVerifyStatusRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocVerifyStatusRequest(String tenantId, String applicationId, String consumerId, String referenceTransactionId) {
    this.tenantId = tenantId;
    this.applicationId = applicationId;
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyStatusRequest tenantId(String tenantId) {
    this.tenantId = tenantId;
    return this;
  }

  /**
   * The number used to identify the customer.
   * @return tenantId
  */
  @NotNull @Size(max = 16)   @Schema(name = "tenantId", example = "equfiaxTest", description = "The number used to identify the customer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tenantId")
  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public DocVerifyStatusRequest applicationId(String applicationId) {
    this.applicationId = applicationId;
    return this;
  }

  /**
   * Application Id used to identify the customer.
   * @return applicationId
  */
  @NotNull @Size(max = 80)   @Schema(name = "applicationId", example = "rome", description = "Application Id used to identify the customer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("applicationId")
  public String getApplicationId() {
    return applicationId;
  }

  public void setApplicationId(String applicationId) {
    this.applicationId = applicationId;
  }

  public DocVerifyStatusRequest consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique id used to identify each idvidual customer. Like email address
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique id used to identify each idvidual customer. Like email address", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public DocVerifyStatusRequest referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Unique id for each request
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", example = "re555-899-aeb0373-54kgfgk", description = "Unique id for each request", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyStatusRequest docVerifyStatusRequest = (DocVerifyStatusRequest) o;
    return Objects.equals(this.tenantId, docVerifyStatusRequest.tenantId) &&
        Objects.equals(this.applicationId, docVerifyStatusRequest.applicationId) &&
        Objects.equals(this.consumerId, docVerifyStatusRequest.consumerId) &&
        Objects.equals(this.referenceTransactionId, docVerifyStatusRequest.referenceTransactionId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(tenantId, applicationId, consumerId, referenceTransactionId);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyStatusRequest {\n");
    sb.append("    tenantId: ").append(toIndentedString(tenantId)).append("\n");
    sb.append("    applicationId: ").append(toIndentedString(applicationId)).append("\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}


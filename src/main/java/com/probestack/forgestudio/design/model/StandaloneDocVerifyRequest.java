package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequestData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * StandaloneDocVerifyRequest
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class StandaloneDocVerifyRequest {

  private String tenantId;

  private String applicationId;

  private String consumerId;

  private String referenceTransactionId;

  private StandaloneDocVerifyRequestData data;

  public StandaloneDocVerifyRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public StandaloneDocVerifyRequest(String tenantId, String applicationId, String consumerId, String referenceTransactionId) {
    this.tenantId = tenantId;
    this.applicationId = applicationId;
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
  }

  public StandaloneDocVerifyRequest tenantId(String tenantId) {
    this.tenantId = tenantId;
    return this;
  }

  /**
   * Get tenantId
   * @return tenantId
  */
  @NotNull   @Schema(name = "tenantId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tenantId")
  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public StandaloneDocVerifyRequest applicationId(String applicationId) {
    this.applicationId = applicationId;
    return this;
  }

  /**
   * Get applicationId
   * @return applicationId
  */
  @NotNull   @Schema(name = "applicationId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("applicationId")
  public String getApplicationId() {
    return applicationId;
  }

  public void setApplicationId(String applicationId) {
    this.applicationId = applicationId;
  }

  public StandaloneDocVerifyRequest consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Get consumerId
   * @return consumerId
  */
  @NotNull   @Schema(name = "consumerId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public StandaloneDocVerifyRequest referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Get referenceTransactionId
   * @return referenceTransactionId
  */
  @NotNull   @Schema(name = "referenceTransactionId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public StandaloneDocVerifyRequest data(StandaloneDocVerifyRequestData data) {
    this.data = data;
    return this;
  }

  /**
   * Get data
   * @return data
  */
  @Valid   @Schema(name = "data", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("data")
  public StandaloneDocVerifyRequestData getData() {
    return data;
  }

  public void setData(StandaloneDocVerifyRequestData data) {
    this.data = data;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    StandaloneDocVerifyRequest standaloneDocVerifyRequest = (StandaloneDocVerifyRequest) o;
    return Objects.equals(this.tenantId, standaloneDocVerifyRequest.tenantId) &&
        Objects.equals(this.applicationId, standaloneDocVerifyRequest.applicationId) &&
        Objects.equals(this.consumerId, standaloneDocVerifyRequest.consumerId) &&
        Objects.equals(this.referenceTransactionId, standaloneDocVerifyRequest.referenceTransactionId) &&
        Objects.equals(this.data, standaloneDocVerifyRequest.data);
  }

  @Override
  public int hashCode() {
    return Objects.hash(tenantId, applicationId, consumerId, referenceTransactionId, data);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class StandaloneDocVerifyRequest {\n");
    sb.append("    tenantId: ").append(toIndentedString(tenantId)).append("\n");
    sb.append("    applicationId: ").append(toIndentedString(applicationId)).append("\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    data: ").append(toIndentedString(data)).append("\n");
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


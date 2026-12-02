package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.Identity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyInitiateRequest
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyInitiateRequest {

  private String tenantId;

  private String applicationId;

  private String consumerId;

  private String referenceTransactionId;

  private Identity identity;

  public DocVerifyInitiateRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocVerifyInitiateRequest(String tenantId, String applicationId, String consumerId, String referenceTransactionId, Identity identity) {
    this.tenantId = tenantId;
    this.applicationId = applicationId;
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
    this.identity = identity;
  }

  public DocVerifyInitiateRequest tenantId(String tenantId) {
    this.tenantId = tenantId;
    return this;
  }

  /**
   * The number used to identify the customer.
   * @return tenantId
  */
  @NotNull @Size(max = 16)   @Schema(name = "tenantId", example = "Equifax", description = "The number used to identify the customer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tenantId")
  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public DocVerifyInitiateRequest applicationId(String applicationId) {
    this.applicationId = applicationId;
    return this;
  }

  /**
   * Application Id used to identify the customer.
   * @return applicationId
  */
  @NotNull @Size(max = 80)   @Schema(name = "applicationId", example = "Equifax", description = "Application Id used to identify the customer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("applicationId")
  public String getApplicationId() {
    return applicationId;
  }

  public void setApplicationId(String applicationId) {
    this.applicationId = applicationId;
  }

  public DocVerifyInitiateRequest consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique id used to identify each indvidual customer a hash value that is uniquely generated for each consumer
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique id used to identify each indvidual customer a hash value that is uniquely generated for each consumer", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public DocVerifyInitiateRequest referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * The number used to identify the transaction. It should be unique every time
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", example = "fdkjs543-asdf23wdfs-asdf2", description = "The number used to identify the transaction. It should be unique every time", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyInitiateRequest identity(Identity identity) {
    this.identity = identity;
    return this;
  }

  /**
   * Get identity
   * @return identity
  */
  @NotNull @Valid   @Schema(name = "identity", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("identity")
  public Identity getIdentity() {
    return identity;
  }

  public void setIdentity(Identity identity) {
    this.identity = identity;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyInitiateRequest docVerifyInitiateRequest = (DocVerifyInitiateRequest) o;
    return Objects.equals(this.tenantId, docVerifyInitiateRequest.tenantId) &&
        Objects.equals(this.applicationId, docVerifyInitiateRequest.applicationId) &&
        Objects.equals(this.consumerId, docVerifyInitiateRequest.consumerId) &&
        Objects.equals(this.referenceTransactionId, docVerifyInitiateRequest.referenceTransactionId) &&
        Objects.equals(this.identity, docVerifyInitiateRequest.identity);
  }

  @Override
  public int hashCode() {
    return Objects.hash(tenantId, applicationId, consumerId, referenceTransactionId, identity);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyInitiateRequest {\n");
    sb.append("    tenantId: ").append(toIndentedString(tenantId)).append("\n");
    sb.append("    applicationId: ").append(toIndentedString(applicationId)).append("\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    identity: ").append(toIndentedString(identity)).append("\n");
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


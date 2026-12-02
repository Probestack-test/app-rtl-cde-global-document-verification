package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.DetailsInner;
import com.probestack.forgestudio.design.model.DocumentDetails;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyStatusResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyStatusResponse implements DocumentVerificationStatus200Response {

  private String consumerId;

  private String referenceTransactionId;

  private String timestamp;

  @Valid
  private List<@Valid DetailsInner> details;

  private DocumentDetails documentDetails;

  public DocVerifyStatusResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocVerifyStatusResponse(String consumerId, String referenceTransactionId) {
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyStatusResponse consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique identifier for each consumer.
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique identifier for each consumer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public DocVerifyStatusResponse referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Unique identifier for each transaction request.
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", example = "fdkjs543-asdf23wdfs-asdf2", description = "Unique identifier for each transaction request.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyStatusResponse timestamp(String timestamp) {
    this.timestamp = timestamp;
    return this;
  }

  /**
   * Timestamp of the transaction
   * @return timestamp
  */
  @Size(max = 80)   @Schema(name = "timestamp", example = "2023-02-16T14:25:00.572Z", description = "Timestamp of the transaction", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("timestamp")
  public String getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
  }

  public DocVerifyStatusResponse details(List<@Valid DetailsInner> details) {
    this.details = details;
    return this;
  }

  public DocVerifyStatusResponse addDetailsItem(DetailsInner detailsItem) {
    if (this.details == null) {
      this.details = new ArrayList<>();
    }
    this.details.add(detailsItem);
    return this;
  }

  /**
   * Get details
   * @return details
  */
  @Valid   @Schema(name = "details", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("details")
  public List<@Valid DetailsInner> getDetails() {
    return details;
  }

  public void setDetails(List<@Valid DetailsInner> details) {
    this.details = details;
  }

  public DocVerifyStatusResponse documentDetails(DocumentDetails documentDetails) {
    this.documentDetails = documentDetails;
    return this;
  }

  /**
   * Get documentDetails
   * @return documentDetails
  */
  @Valid   @Schema(name = "documentDetails", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("documentDetails")
  public DocumentDetails getDocumentDetails() {
    return documentDetails;
  }

  public void setDocumentDetails(DocumentDetails documentDetails) {
    this.documentDetails = documentDetails;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyStatusResponse docVerifyStatusResponse = (DocVerifyStatusResponse) o;
    return Objects.equals(this.consumerId, docVerifyStatusResponse.consumerId) &&
        Objects.equals(this.referenceTransactionId, docVerifyStatusResponse.referenceTransactionId) &&
        Objects.equals(this.timestamp, docVerifyStatusResponse.timestamp) &&
        Objects.equals(this.details, docVerifyStatusResponse.details) &&
        Objects.equals(this.documentDetails, docVerifyStatusResponse.documentDetails);
  }

  @Override
  public int hashCode() {
    return Objects.hash(consumerId, referenceTransactionId, timestamp, details, documentDetails);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyStatusResponse {\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    timestamp: ").append(toIndentedString(timestamp)).append("\n");
    sb.append("    details: ").append(toIndentedString(details)).append("\n");
    sb.append("    documentDetails: ").append(toIndentedString(documentDetails)).append("\n");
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


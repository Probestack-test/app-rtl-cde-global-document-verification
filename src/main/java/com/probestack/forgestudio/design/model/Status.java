package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Status
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class Status {

  private String code;

  private String msg;

  private String detailedMsg;

  public Status() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public Status(String code, String msg, String detailedMsg) {
    this.code = code;
    this.msg = msg;
    this.detailedMsg = detailedMsg;
  }

  public Status code(String code) {
    this.code = code;
    return this;
  }

  /**
   * Decision code.
   * @return code
  */
  @NotNull   @Schema(name = "code", example = "PENDING_DECISION", description = "Decision code.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("code")
  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public Status msg(String msg) {
    this.msg = msg;
    return this;
  }

  /**
   * Decision Message.
   * @return msg
  */
  @NotNull   @Schema(name = "msg", example = "Pending Decision", description = "Decision Message.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("msg")
  public String getMsg() {
    return msg;
  }

  public void setMsg(String msg) {
    this.msg = msg;
  }

  public Status detailedMsg(String detailedMsg) {
    this.detailedMsg = detailedMsg;
    return this;
  }

  /**
   * Decision reason
   * @return detailedMsg
  */
  @NotNull   @Schema(name = "detailedMsg", example = "Consumer Results not available yet. $orchId=deviceChar", description = "Decision reason", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("detailedMsg")
  public String getDetailedMsg() {
    return detailedMsg;
  }

  public void setDetailedMsg(String detailedMsg) {
    this.detailedMsg = detailedMsg;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Status status = (Status) o;
    return Objects.equals(this.code, status.code) &&
        Objects.equals(this.msg, status.msg) &&
        Objects.equals(this.detailedMsg, status.detailedMsg);
  }

  @Override
  public int hashCode() {
    return Objects.hash(code, msg, detailedMsg);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Status {\n");
    sb.append("    code: ").append(toIndentedString(code)).append("\n");
    sb.append("    msg: ").append(toIndentedString(msg)).append("\n");
    sb.append("    detailedMsg: ").append(toIndentedString(detailedMsg)).append("\n");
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


package org.example._7_tuflogger.tuf.model;

public class LogConfiguration {

  private LogLevel rootLevel;

  public LogConfiguration(){
    this.rootLevel = LogLevel.INFO;
  }

  public LogConfiguration(LogLevel rootLevel){
    this.rootLevel = rootLevel;
  }

  public LogLevel getRootLevel() {
    return rootLevel;
  }

  public void setRootLevel(LogLevel rootLevel) {
    this.rootLevel = rootLevel;
  }
}

package com.pthanureddy.claims.process;

import com.pthanureddy.claims.application.ClaimView;

public interface ProcessGateway {
  String start(ClaimView claim);
}

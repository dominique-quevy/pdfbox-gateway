{{/
Expand the name of the chart.
/}}
{{- define "pdfbox-gateway.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{/
Create a default fully qualified app name.
/}}
{{- define "pdfbox-gateway.fullname" -}}
{{- $name := default .Chart.Name .Values.nameOverride -}}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{/
Service account name
/}}
{{- define "pdfbox-gateway.serviceAccountName" -}}
{{- if .Values.serviceAccount.create -}}
{{- default (include "pdfbox-gateway.fullname" .) .Values.serviceAccount.name -}}
{{- else -}}
{{- default "default" .Values.serviceAccount.name -}}
{{- end -}}
{{- end -}}

{{/
Compute OIDC issuer/jwks from tenantId if provided
/}}
{{- define "pdfbox-gateway.oidc.issuer" -}}
{{- if .Values.mesh.oidc.issuer -}}
{{ .Values.mesh.oidc.issuer }}
{{- else if .Values.mesh.oidc.tenantId -}}
{{ printf "https://login.microsoftonline.com/%s/v2.0" .Values.mesh.oidc.tenantId }}
{{- else -}}
{{ "" }}
{{- end -}}
{{- end -}}

{{- define "pdfbox-gateway.oidc.jwks" -}}
{{- if .Values.mesh.oidc.jwksUri -}}
{{ .Values.mesh.oidc.jwksUri }}
{{- else if .Values.mesh.oidc.tenantId -}}
{{ printf "https://login.microsoftonline.com/%s/discovery/v2.0/keys" .Values.mesh.oidc.tenantId }}
{{- else -}}
{{ "" }}
{{- end -}}
{{- end -}}

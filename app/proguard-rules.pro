# ProGuard/R8 rules for DAWN V1. Keep defaults; add keep rules when serialization
# or reflection libraries are introduced. Kotlinx.serialization uses generated
# serializers; no broad keep rule is required for the current model package.

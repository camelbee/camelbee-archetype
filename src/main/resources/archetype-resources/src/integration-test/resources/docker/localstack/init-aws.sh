#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#!/bin/bash

#if( $interfaces.contains("AWSDYNAMODB"))
awslocal dynamodb create-table \
  --table-name camelbee_order_events \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST

awslocal dynamodb create-table \
  --table-name camelbee_order_event_results \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST
#end

#if( $backends.contains("AWSDYNAMODB"))
awslocal dynamodb create-table \
  --table-name camelbee_purchases \
  --attribute-definitions \
    AttributeName=id,AttributeType=S \
    AttributeName=salesChannel,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST \
  --global-secondary-indexes \
    '[{"IndexName":"salesChannel-id-index","KeySchema":[{"AttributeName":"salesChannel","KeyType":"HASH"},{"AttributeName":"id","KeyType":"RANGE"}],"Projection":{"ProjectionType":"ALL"}}]'
#end

#if($interfaces.contains("AWSSQS"))
#set($awssqsInterfaceVar = "AWSSQS")
#set($awssqsIntOps = "#getInterfaceOperations($awssqsInterfaceVar)")
#set($awssqsIntDetails = "#getInterfaceDetails($awssqsInterfaceVar)")
# Create SQS northbound DLQ and main queues for interface (maxReceiveCount=2, VisibilityTimeout=2s)
#if($awssqsIntOps.contains("CRO"))
#if($awssqsIntDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createorder-queue-json-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createorder-queue-json \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-createorder-queue-json-dlq\"}"}'
#end
#if($awssqsIntDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createorder-queue-xml-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createorder-queue-xml \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-createorder-queue-xml-dlq\"}"}'
#end
#end
#if($awssqsIntOps.contains("CRB"))
#if($awssqsIntDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createordersbatch-queue-json-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createordersbatch-queue-json \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-createordersbatch-queue-json-dlq\"}"}'
#end
#if($awssqsIntDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createordersbatch-queue-xml-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-createordersbatch-queue-xml \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-createordersbatch-queue-xml-dlq\"}"}'
#end
#end
#if($awssqsIntOps.contains("REO"))
#if($awssqsIntDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-replaceorder-queue-json-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-replaceorder-queue-json \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-replaceorder-queue-json-dlq\"}"}'
#end
#if($awssqsIntDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-replaceorder-queue-xml-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-replaceorder-queue-xml \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-replaceorder-queue-xml-dlq\"}"}'
#end
#end
#if($awssqsIntOps.contains("UPO"))
#if($awssqsIntDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-updateorder-queue-json-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-updateorder-queue-json \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-updateorder-queue-json-dlq\"}"}'
#end
#if($awssqsIntDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-updateorder-queue-xml-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-updateorder-queue-xml \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-updateorder-queue-xml-dlq\"}"}'
#end
#end
#if($awssqsIntOps.contains("DEO"))
#if($awssqsIntDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-deleteorder-queue-json-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-deleteorder-queue-json \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-deleteorder-queue-json-dlq\"}"}'
#end
#if($awssqsIntDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-deleteorder-queue-xml-dlq
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-northbound-deleteorder-queue-xml \
  --attributes '{"VisibilityTimeout":"2","RedrivePolicy":"{\"maxReceiveCount\":2,\"deadLetterTargetArn\":\"arn:aws:sqs:us-east-1:000000000000:${serviceName.toLowerCase()}-northbound-deleteorder-queue-xml-dlq\"}"}'
#end
#end
#end
#if($backends.contains("AWSSQS"))
#set($awssqsBackendVar = "AWSSQS")
#set($awssqsBkOps = "#getBackendOperations($awssqsBackendVar)")
#set($awssqsBkDetails = "#getBackendDetails($awssqsBackendVar)")
# Create SQS southbound queues for backend
#if($awssqsBkOps.contains("CRO"))
#if($awssqsBkDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-createorder-queue-json
#end
#if($awssqsBkDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-createorder-queue-xml
#end
#end
#if($awssqsBkOps.contains("CRB"))
#if($awssqsBkDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-createordersbatch-queue-json
#end
#if($awssqsBkDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-createordersbatch-queue-xml
#end
#end
#if($awssqsBkOps.contains("REO"))
#if($awssqsBkDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-replaceorder-queue-json
#end
#if($awssqsBkDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-replaceorder-queue-xml
#end
#end
#if($awssqsBkOps.contains("UPO"))
#if($awssqsBkDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-updateorder-queue-json
#end
#if($awssqsBkDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-updateorder-queue-xml
#end
#end
#if($awssqsBkOps.contains("DEO"))
#if($awssqsBkDetails.contains("JSON"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-deleteorder-queue-json
#end
#if($awssqsBkDetails.contains("XML"))
awslocal sqs create-queue --queue-name ${serviceName.toLowerCase()}-southbound-deleteorder-queue-xml
#end
#end
#end
#if($backends.contains("AWSSNS"))
#set($awssnsBackendVar = "AWSSNS")
#set($awsSnsBkOps = "#getBackendOperations($awssnsBackendVar)")
#set($awsSnsBkDetails = "#getBackendDetails($awssnsBackendVar)")
# Create SNS southbound topics for backend
#if($awsSnsBkOps.contains("CRO"))
#if($awsSnsBkDetails.contains("JSON"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-createorder-topic-sns-json
#end
#if($awsSnsBkDetails.contains("XML"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-createorder-topic-sns-xml
#end
#end
#if($awsSnsBkOps.contains("REO"))
#if($awsSnsBkDetails.contains("JSON"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-replaceorder-topic-sns-json
#end
#if($awsSnsBkDetails.contains("XML"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-replaceorder-topic-sns-xml
#end
#end
#if($awsSnsBkOps.contains("UPO"))
#if($awsSnsBkDetails.contains("JSON"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-updateorder-topic-sns-json
#end
#if($awsSnsBkDetails.contains("XML"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-updateorder-topic-sns-xml
#end
#end
#if($awsSnsBkOps.contains("DEO"))
#if($awsSnsBkDetails.contains("JSON"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-deleteorder-topic-sns-json
#end
#if($awsSnsBkDetails.contains("XML"))
awslocal sns create-topic --name ${serviceName.toLowerCase()}-southbound-deleteorder-topic-sns-xml
#end
#end
#end
#if($interfaces.contains("AWSS3"))
# Create S3 northbound bucket for interface
awslocal s3 mb s3://${serviceName.toLowerCase()}-northbound-events-bucket
#end
#if($backends.contains("AWSS3"))
# Create S3 southbound bucket for backend
awslocal s3 mb s3://${serviceName.toLowerCase()}-southbound-events-bucket
#end

echo "LOCALSTACK_INIT_COMPLETE"
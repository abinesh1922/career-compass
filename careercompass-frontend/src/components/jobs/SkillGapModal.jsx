import React, { useState, Fragment } from 'react';
import { Dialog, Transition } from '@headlessui/react';
import { XMarkIcon, CheckCircleIcon, XCircleIcon } from '@heroicons/react/24/outline';

const SkillGapModal = ({ isOpen, onClose, jobTitle, analysis, loading }) => {
    if (!analysis && !loading) return null;

    return (
        <Transition.Root show={isOpen} as={Fragment}>
            <Dialog as="div" className="relative z-50" onClose={onClose}>
                <Transition.Child
                    as={Fragment}
                    enter="ease-out duration-300"
                    enterFrom="opacity-0"
                    enterTo="opacity-100"
                    leave="ease-in duration-200"
                    leaveFrom="opacity-100"
                    leaveTo="opacity-0"
                >
                    <div className="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" />
                </Transition.Child>

                <div className="fixed inset-0 z-10 overflow-y-auto">
                    <div className="flex min-h-full items-end justify-center p-4 text-center sm:items-center sm:p-0">
                        <Transition.Child
                            as={Fragment}
                            enter="ease-out duration-300"
                            enterFrom="opacity-0 translate-y-4 sm:translate-y-0 sm:scale-95"
                            enterTo="opacity-100 translate-y-0 sm:scale-100"
                            leave="ease-in duration-200"
                            leaveFrom="opacity-100 translate-y-0 sm:scale-100"
                            leaveTo="opacity-0 translate-y-4 sm:translate-y-0 sm:scale-95"
                        >
                            <Dialog.Panel className="relative transform overflow-hidden rounded-lg bg-white px-4 pb-4 pt-5 text-left shadow-xl transition-all sm:my-8 sm:w-full sm:max-w-3xl sm:p-6">
                                <div className="absolute right-0 top-0 pr-4 pt-4">
                                    <button
                                        type="button"
                                        className="rounded-md bg-white text-gray-400 hover:text-gray-500 focus:outline-none"
                                        onClick={onClose}
                                    >
                                        <span className="sr-only">Close</span>
                                        <XMarkIcon className="h-6 w-6" aria-hidden="true" />
                                    </button>
                                </div>

                                {loading ? (
                                    <div className="text-center py-12">
                                        <div className="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
                                        <p className="mt-4 text-gray-600">Analyzing your skill match with AI...</p>
                                    </div>
                                ) : (
                                    <>
                                        <div className="sm:flex sm:items-start">
                                            <div className="mt-3 w-full text-center sm:mt-0 sm:text-left">
                                                <Dialog.Title as="h3" className="text-2xl font-semibold leading-6 text-gray-900 mb-2">
                                                    Skill Match Analysis
                                                </Dialog.Title>
                                                <p className="text-sm text-gray-500 mb-6">{jobTitle}</p>

                                                {/* Match Percentage */}
                                                {analysis?.matchPercentage !== undefined && (
                                                    <div className="mb-8">
                                                        <div className="flex items-center justify-between mb-2">
                                                            <span className="text-sm font-medium text-gray-700">Overall Match</span>
                                                            <span className="text-2xl font-bold text-primary-600">
                                                                {analysis.matchPercentage}%
                                                            </span>
                                                        </div>
                                                        <div className="w-full bg-gray-200 rounded-full h-3">
                                                            <div
                                                                className={`h-3 rounded-full transition-all ${analysis.matchPercentage >= 70
                                                                        ? 'bg-green-500'
                                                                        : analysis.matchPercentage >= 50
                                                                            ? 'bg-yellow-500'
                                                                            : 'bg-red-500'
                                                                    }`}
                                                                style={{ width: `${analysis.matchPercentage}%` }}
                                                            ></div>
                                                        </div>
                                                    </div>
                                                )}

                                                {/* Summary */}
                                                {analysis?.summary && (
                                                    <div className="mb-6 p-4 bg-blue-50 border border-blue-200 rounded-lg">
                                                        <h4 className="text-sm font-semibold text-blue-900 mb-2">AI Assessment</h4>
                                                        <p className="text-sm text-blue-800">{analysis.summary}</p>
                                                    </div>
                                                )}

                                                <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                                                    {/* Matching Skills */}
                                                    <div>
                                                        <h4 className="flex items-center text-sm font-semibold text-gray-900 mb-3">
                                                            <CheckCircleIcon className="h-5 w-5 text-green-500 mr-2" />
                                                            Matching Skills ({analysis?.matchingSkills?.length || 0})
                                                        </h4>
                                                        <div className="space-y-2 max-h-64 overflow-y-auto">
                                                            {analysis?.matchingSkills?.length > 0 ? (
                                                                analysis.matchingSkills.map((skill, index) => (
                                                                    <div
                                                                        key={index}
                                                                        className="flex items-center p-2 bg-green-50 border border-green-200 rounded-md"
                                                                    >
                                                                        <CheckCircleIcon className="h-4 w-4 text-green-600 mr-2 flex-shrink-0" />
                                                                        <span className="text-sm text-green-900">{skill}</span>
                                                                    </div>
                                                                ))
                                                            ) : (
                                                                <p className="text-sm text-gray-500 italic">No matching skills found</p>
                                                            )}
                                                        </div>
                                                    </div>

                                                    {/* Missing Skills */}
                                                    <div>
                                                        <h4 className="flex items-center text-sm font-semibold text-gray-900 mb-3">
                                                            <XCircleIcon className="h-5 w-5 text-orange-500 mr-2" />
                                                            Skills to Learn ({analysis?.missingSkills?.length || 0})
                                                        </h4>
                                                        <div className="space-y-2 max-h-64 overflow-y-auto">
                                                            {analysis?.missingSkills?.length > 0 ? (
                                                                analysis.missingSkills.map((skill, index) => (
                                                                    <div
                                                                        key={index}
                                                                        className="flex items-center p-2 bg-orange-50 border border-orange-200 rounded-md"
                                                                    >
                                                                        <XCircleIcon className="h-4 w-4 text-orange-600 mr-2 flex-shrink-0" />
                                                                        <span className="text-sm text-orange-900">{skill}</span>
                                                                    </div>
                                                                ))
                                                            ) : (
                                                                <p className="text-sm text-gray-500 italic">You have all required skills!</p>
                                                            )}
                                                        </div>
                                                    </div>
                                                </div>

                                                {/* Recommendations */}
                                                {analysis?.recommendations && analysis.recommendations.length > 0 && (
                                                    <div className="mt-6 p-4 bg-purple-50 border border-purple-200 rounded-lg">
                                                        <h4 className="text-sm font-semibold text-purple-900 mb-3">
                                                            💡 AI Recommendations
                                                        </h4>
                                                        <ul className="space-y-2">
                                                            {analysis.recommendations.map((rec, index) => (
                                                                <li key={index} className="flex items-start text-sm text-purple-800">
                                                                    <span className="mr-2">•</span>
                                                                    <span>{rec}</span>
                                                                </li>
                                                            ))}
                                                        </ul>
                                                    </div>
                                                )}
                                            </div>
                                        </div>

                                        <div className="mt-6 flex justify-end">
                                            <button
                                                type="button"
                                                className="rounded-md bg-primary-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-primary-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary-600"
                                                onClick={onClose}
                                            >
                                                Close
                                            </button>
                                        </div>
                                    </>
                                )}
                            </Dialog.Panel>
                        </Transition.Child>
                    </div>
                </div>
            </Dialog>
        </Transition.Root>
    );
};

export default SkillGapModal;
